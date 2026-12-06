package com.wikicook.admin.controller;

import com.wikicook.admin.dto.AdminUserDossierDto;
import com.wikicook.admin.dto.AdminUserPageDto;
import com.wikicook.admin.service.AdminUserQueryService;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.AdministratorOnly;
import com.wikicook.common.security.ModeratorOnly;
import com.wikicook.common.security.Role;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read-model user governance endpoints ({@code US3}, {@code AD07-Users}) and Administrator audit-actor
 * display-name lookup ({@code AD10-AuditLog}).
 *
 * <p>Coexists cleanly with Module {@code 010}'s {@code AccountAdminController} under {@code /api/v1/admin/users}.
 */
@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "User Governance", description = "Masked user directory search, infraction dossier & audit actor lookup")
public class AdminUserController {

    private final AdminUserQueryService userQueryService;

    public AdminUserController(AdminUserQueryService userQueryService) {
        this.userQueryService = userQueryService;
    }

    @Operation(summary = "Tìm kiếm và liệt kê danh sách người dùng có che email (AD07)")
    @GetMapping
    @ModeratorOnly
    public AdminUserPageDto listUsers(
            @RequestParam(required = false) @Size(max = 100) String query,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return userQueryService.searchUsers(query, role, status, page, size);
    }

    @Operation(summary = "Xem hồ sơ thống kê và lịch sử kỷ luật của người dùng (AD07)")
    @GetMapping("/{id}/dossier")
    @ModeratorOnly
    public AdminUserDossierDto getUserDossier(@PathVariable long id) {
        return userQueryService.getUserDossier(id);
    }

    @Operation(summary = "Tra cứu tên hiển thị theo lô ID người thực hiện cho nhật ký kiểm toán (AD10)")
    @GetMapping("/actors")
    @AdministratorOnly
    public Map<Long, String> lookupAuditActorNames(@RequestParam("ids") List<Long> ids) {
        return userQueryService.lookupActorNames(ids);
    }
}
