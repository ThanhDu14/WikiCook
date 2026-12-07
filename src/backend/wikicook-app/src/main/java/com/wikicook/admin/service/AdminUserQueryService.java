package com.wikicook.admin.service;

import com.wikicook.admin.dto.AdminUserDossierDto;
import com.wikicook.admin.dto.AdminUserDossierDto.InfractionHistoryItemDto;
import com.wikicook.admin.dto.AdminUserListItemDto;
import com.wikicook.admin.dto.AdminUserPageDto;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.repository.AdminUserQueryRepository;
import com.wikicook.admin.repository.AdminUserQueryRepository.RawUserDossierHeader;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read-model service for user account governance ({@code US3}, {@code AD07-Users}) and Administrator
 * audit-actor display-name resolution ({@code AD10-AuditLog}).
 *
 * <p>Direct account mutations (role change, suspension, permanent ban, reinstatement) reuse Module {@code 010}'s
 * {@code AccountAdminController} and {@code AccountAdminFacade} without duplication.
 */
@Service
public class AdminUserQueryService {

    private final AdminUserQueryRepository repository;

    public AdminUserQueryService(AdminUserQueryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public AdminUserPageDto searchUsers(String query, Role role, AccountStatus status, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 50);
        String normalizedQuery = (query == null || query.isBlank()) ? null : query.trim();

        List<AdminUserListItemDto> items = repository.searchUsers(normalizedQuery, role, status, safePage, safeSize)
                .stream()
                .map(r -> new AdminUserListItemDto(
                        r.id(),
                        r.displayName(),
                        maskEmail(r.email()),
                        r.role(),
                        r.status(),
                        r.activeSanctionEndsAt(),
                        r.createdAt(),
                        r.publishedRecipeCount()))
                .toList();

        long total = repository.countUsers(normalizedQuery, role, status);
        int totalPages = total == 0 ? 0 : (int) Math.ceil((double) total / safeSize);
        return new AdminUserPageDto(items, total, totalPages, safePage, safeSize);
    }

    @Transactional(readOnly = true)
    public AdminUserDossierDto getUserDossier(long userId) {
        RawUserDossierHeader header = repository.findUserDossierHeader(userId)
                .orElseThrow(() -> AdminDomainException.notFound("Không tìm thấy người dùng với ID: " + userId));
        List<InfractionHistoryItemDto> history = repository.findUserInfractionHistory(userId);

        return new AdminUserDossierDto(
                header.id(),
                header.displayName(),
                maskEmail(header.email()),
                header.role(),
                header.status(),
                header.emailVerified(),
                header.createdAt(),
                header.publishedRecipeCount(),
                header.reviewCount(),
                header.openReportCount(),
                header.warningCount(),
                history);
    }

    @Transactional(readOnly = true)
    public Map<Long, String> lookupActorNames(List<Long> ids) {
        if (ids == null || ids.isEmpty() || ids.size() > 100) {
            throw AdminDomainException.validationError("Danh sách ID tra cứu phải từ 1 đến tối đa 100 mục.");
        }
        Set<Long> uniqueIds = new LinkedHashSet<>();
        for (Long id : ids) {
            if (id != null) {
                uniqueIds.add(id);
            }
        }
        if (uniqueIds.isEmpty()) {
            throw AdminDomainException.validationError("Danh sách ID tra cứu không hợp lệ.");
        }
        return repository.findActorDisplayNamesByIds(uniqueIds);
    }

    /**
     * Masks an email address as {@code <first-char>***@<domain>} (e.g. {@code nguyen.an@gmail.com -> n***@gmail.com}).
     */
    public static String maskEmail(String email) {
        if (email == null) {
            return "***";
        }
        String trimmed = email.trim();
        int atIndex = trimmed.indexOf('@');
        if (atIndex <= 0 || atIndex == trimmed.length() - 1) {
            return "***";
        }
        return trimmed.charAt(0) + "***" + trimmed.substring(atIndex);
    }
}
