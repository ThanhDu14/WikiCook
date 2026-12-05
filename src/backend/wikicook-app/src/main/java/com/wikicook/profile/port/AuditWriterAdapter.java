package com.wikicook.profile.port;

import com.wikicook.auth.api.AuditWriter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * {@link ProfileAuditPort} over the audit log of spec 010 (T116, FR-042): one row per action, the user as actor and
 * target, in the transaction of the caller. {@code AuditWriter} refuses {@code email} and {@code displayName} in the
 * details; the profile module sends no email, name, password or dietary value (research R14).
 */

public class AuditWriterAdapter implements ProfileAuditPort {

    private final AuditWriter audit;

    public AuditWriterAdapter(AuditWriter audit) {
        this.audit = audit;
    }

    @Override
    public void record(long userId, String action, Map<String, ?> details) {
        audit.write(action, userId, "USER", userId, new LinkedHashMap<>(details));
    }
}
