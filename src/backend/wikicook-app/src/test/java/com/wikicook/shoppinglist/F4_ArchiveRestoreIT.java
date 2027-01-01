package com.wikicook.shoppinglist;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.wikicook.support.HeaderCurrentUser;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(HeaderCurrentUser.class)
class F4_ArchiveRestoreIT {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>(
            DockerImageName.parse("pgvector/pgvector:pg16").asCompatibleSubstituteFor("postgres"));

    @Autowired
    private TestRestTemplate http;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final Long testUserId = 9401L;
    private final Long initialListId = 9401L;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM shopping_lists WHERE user_id = ?", testUserId);
        jdbcTemplate.update("INSERT INTO users (id, email, display_name) OVERRIDING SYSTEM VALUE VALUES (?, 'f4_user@example.com', 'F4 User') ON CONFLICT (id) DO NOTHING", testUserId);
        jdbcTemplate.update("INSERT INTO shopping_lists (id, user_id, title, status) OVERRIDING SYSTEM VALUE VALUES (?, ?, 'Initial Active List', 'ACTIVE') ON CONFLICT (id) DO NOTHING", initialListId, testUserId);
    }

    @Test
    @DisplayName("F4: POST /active/archive then POST /{id}/restore when another active list exists must return 200")
    void archiveAndRestoreSucceedsWithoutUniqueConstraintViolation() {
        HttpHeaders headers = new HttpHeaders();
        headers.set(HeaderCurrentUser.HEADER, String.valueOf(testUserId));
        HttpEntity<Void> request = new HttpEntity<>(headers);

        // 1. Archive active list (creates new active list)
        ResponseEntity<String> archiveResponse = http.exchange(
                "/api/v1/shopping-lists/active/archive",
                HttpMethod.POST,
                request,
                String.class
        );
        assertThat(archiveResponse.getStatusCode()).as("POST /active/archive should succeed with 201 CREATED").isEqualTo(HttpStatus.CREATED);

        Long intermediateActiveId = jdbcTemplate.queryForObject(
                "SELECT id FROM shopping_lists WHERE user_id = ? AND status = 'ACTIVE'",
                Long.class,
                testUserId
        );
        assertThat(intermediateActiveId).isNotNull().isNotEqualTo(initialListId);

        // 2. Restore previous list (must archive the current active list and make 9401 active)
        ResponseEntity<String> restoreResponse = http.exchange(
                "/api/v1/shopping-lists/" + initialListId + "/restore",
                HttpMethod.POST,
                request,
                String.class
        );
        assertThat(restoreResponse.getStatusCode()).as("POST /{id}/restore should succeed with 200 OK").isEqualTo(HttpStatus.OK);

        // 3. Assert with JdbcTemplate: exactly one list with status ACTIVE (id 9401) and intermediate list has status ARCHIVED
        List<Long> activeListIds = jdbcTemplate.queryForList(
                "SELECT id FROM shopping_lists WHERE user_id = ? AND status = 'ACTIVE'",
                Long.class,
                testUserId
        );
        assertThat(activeListIds).as("There must be exactly one ACTIVE shopping list with id 9401").containsExactly(initialListId);

        String intermediateListStatus = jdbcTemplate.queryForObject(
                "SELECT status FROM shopping_lists WHERE id = ?",
                String.class,
                intermediateActiveId
        );
        assertThat(intermediateListStatus).as("The list archived by restore must have status ARCHIVED").isEqualTo("ARCHIVED");
    }

    @Test
    @DisplayName("DELETE /{id} removes an owned ARCHIVED list along with its items and sources, and rejects ACTIVE list")
    void deleteArchivedListCascadesItemsAndSources() {
        Long archivedListId = 9402L;
        jdbcTemplate.update(
                "INSERT INTO shopping_lists (id, user_id, title, status, archived_at) OVERRIDING SYSTEM VALUE VALUES (?, ?, 'Archived To Delete', 'ARCHIVED', NOW())",
                archivedListId, testUserId
        );
        Long itemId = jdbcTemplate.queryForObject(
                "INSERT INTO shopping_list_items (list_id, client_uuid, custom_name, aisle_category_id) VALUES (?, gen_random_uuid(), 'Hành lá', 6) RETURNING id",
                Long.class,
                archivedListId
        );
        jdbcTemplate.update(
                "INSERT INTO shopping_list_item_sources (item_id, recipe_title_snapshot, scaled_servings) VALUES (?, 'Phở bò', 2)",
                itemId
        );

        HttpHeaders headers = new HttpHeaders();
        headers.set(HeaderCurrentUser.HEADER, String.valueOf(testUserId));
        HttpEntity<Void> request = new HttpEntity<>(headers);

        ResponseEntity<Void> activeDeleteResponse = http.exchange(
                "/api/v1/shopping-lists/" + initialListId,
                HttpMethod.DELETE,
                request,
                Void.class
        );
        assertThat(activeDeleteResponse.getStatusCode().is4xxClientError())
                .as("Deleting an ACTIVE shopping list must be rejected with 4xx")
                .isTrue();

        ResponseEntity<Void> deleteResponse = http.exchange(
                "/api/v1/shopping-lists/" + archivedListId,
                HttpMethod.DELETE,
                request,
                Void.class
        );
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        Integer listCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shopping_lists WHERE id = ?", Integer.class, archivedListId);
        Integer itemCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shopping_list_items WHERE list_id = ?", Integer.class, archivedListId);
        Integer sourceCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shopping_list_item_sources WHERE item_id = ?", Integer.class, itemId);
        Integer activeCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM shopping_lists WHERE id = ?", Integer.class, initialListId);

        assertThat(listCount).isZero();
        assertThat(itemCount).isZero();
        assertThat(sourceCount).isZero();
        assertThat(activeCount).isEqualTo(1);
    }
}
