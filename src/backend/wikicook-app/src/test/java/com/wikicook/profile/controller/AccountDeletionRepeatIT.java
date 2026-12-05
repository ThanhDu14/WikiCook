package com.wikicook.profile.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.wikicook.common.media.MediaStorage;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import com.wikicook.profile.support.DeletionFixtures;
import com.wikicook.profile.support.DeletionFixtures.Seeded;
import com.wikicook.review.service.StorageService;
import com.wikicook.support.AbstractPostgresIT;
import com.wikicook.support.AuthTestSupport;
import com.wikicook.support.AuthTestSupport.SignedIn;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Spec 011 T092 (Edge: Repeated clicks): two requests at once delete once and leave one audit entry; two Administrators
 * deleting themselves at once do not deadlock and leave one of them (010 FR-023, the lock order of the guard).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(AuthTestSupport.class)
class AccountDeletionRepeatIT extends AbstractPostgresIT {

    @Autowired
    MockMvc mvc;

    @Autowired
    JdbcTemplate jdbc;

    @Autowired
    AuthTestSupport support;

    @Autowired
    MediaStorage avatars;

    @Autowired
    StorageService cooksnapFiles;

    private DeletionFixtures fixtures;

    @BeforeEach
    void setUp() {
        support.resetThrottle();
        fixtures = new DeletionFixtures(jdbc, support, avatars, cooksnapFiles);
        jdbc.update("UPDATE users SET role = 'MEMBER' WHERE role = 'ADMINISTRATOR'");
    }

    private int delete(SignedIn who) throws Exception {
        return mvc.perform(post("/api/v1/me/deletion").header("Authorization", who.bearer()).contentType("application/json")
                .content("{\"confirmation\":\"DELETE\"}")).andReturn().getResponse().getStatus();
    }

    /** Runs the calls together (all start after the same signal) and returns their statuses. */
    private List<Integer> together(List<Callable<Integer>> calls) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(calls.size());
        try {
            CountDownLatch start = new CountDownLatch(1);
            List<Future<Integer>> futures = new ArrayList<>();
            for (Callable<Integer> call : calls) {
                futures.add(pool.submit(() -> {
                    start.await();
                    return call.call();
                }));
            }
            start.countDown();
            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> future : futures) {
                statuses.add(future.get(60, TimeUnit.SECONDS));
            }
            return statuses;
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    @DisplayName("Edge: Repeated clicks: the same request twice at once - one 204, the other is refused, one audit entry, one deletion")
    void sameRequestTwice() throws Exception {
        Seeded seeded = fixtures.seed();

        List<Integer> statuses = together(List.of(() -> delete(seeded.me()), () -> delete(seeded.me())));

        assertThat(statuses.stream().filter(s -> s == 204).count()).isEqualTo(1);
        assertThat(statuses.stream().filter(s -> s != 204)).allMatch(s -> s == 401 || s == 404);
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE id = ?", seeded.me().userId())).isZero();
        assertThat(fixtures.count("SELECT count(*) FROM audit_logs WHERE action = 'ACCOUNT_DELETED' AND target_id = ?",
                seeded.me().userId())).isEqualTo(1);
    }

    @Test
    @DisplayName("FR-023: two Administrators delete themselves at once - no deadlock, exactly one is deleted, the other is the last one")
    void twoAdministrators() throws Exception {
        SignedIn[] admins = new SignedIn[2];
        for (int i = 0; i < 2; i++) {
            long id = support.createUser(Role.ADMINISTRATOR, AccountStatus.ACTIVE, true);
            long session = support.session(id);
            support.reauthenticated(session, Instant.now());
            admins[i] = new SignedIn(id, session, support.jwt(id, session));
        }

        List<Integer> statuses = together(List.of(() -> delete(admins[0]), () -> delete(admins[1])));

        assertThat(statuses).containsExactlyInAnyOrder(204, 409);
        assertThat(fixtures.count("SELECT count(*) FROM users WHERE role = 'ADMINISTRATOR' AND status = 'ACTIVE'")).isEqualTo(1);
    }
}
