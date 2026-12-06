package com.wikicook.auth.service;

import com.wikicook.auth.api.PasswordService;
import com.wikicook.auth.repository.UserAccountRepository;
import com.wikicook.auth.security.BcryptBulkhead;
import com.wikicook.auth.validation.ValidPasswordValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * {@link PasswordService} over the sign-in encoder, the BCrypt bulkhead and {@link PasswordCheckLimiter}. It is not
 * transactional on purpose: a transaction around {@link #checkCurrent} would hold a connection while BCrypt runs and would
 * undo the counter when the caller rolls back.
 */
@Service
public class PasswordServiceImpl implements PasswordService {

    private final UserAccountRepository users;
    private final PasswordEncoder encoder;
    private final BcryptBulkhead bulkhead;
    private final PasswordCheckLimiter limiter;

    public PasswordServiceImpl(UserAccountRepository users, PasswordEncoder encoder, BcryptBulkhead bulkhead,
            PasswordCheckLimiter limiter) {
        this.users = users;
        this.encoder = encoder;
        this.bulkhead = bulkhead;
        this.limiter = limiter;
    }

    @Override
    public void validate(String password, String normalizedEmail) {
        List<Map<String, String>> errors = new ArrayList<>();
        for (String code : ValidPasswordValidator.problems(password)) {
            errors.add(Map.of("field", "newPassword", "code", code));
        }
        if (errors.isEmpty() && EmailNormalizer.normalize(password).equals(normalizedEmail)) {
            errors.add(Map.of("field", "newPassword", "code", "PASSWORD_EQUALS_EMAIL"));
        }
        if (!errors.isEmpty()) {
            throw AuthException.validation("The request is not valid").with("errors", errors);
        }
    }

    @Override
    public String hash(String password) {
        return bulkhead.run(() -> encoder.encode(password));
    }

    @Override
    public boolean checkCurrent(long userId, String password) {
        String stored = users.findById(userId).map(user -> user.getPasswordHash()).orElse(null);
        if (stored == null) {
            return false; // Google only: nothing to guess, nothing to count
        }
        limiter.admit(userId);
        boolean right = bulkhead.run(() -> encoder.matches(password, stored));
        if (right) {
            limiter.cleared(userId);
        }
        return right;
    }
}
