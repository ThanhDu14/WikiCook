package com.wikicook.admin.exception;

import org.springframework.http.ProblemDetail;

/**
 * Typed domain exception for {@code com.wikicook.admin} mapped to RFC 7807 {@link ProblemDetail}
 * by {@link com.wikicook.admin.controller.AdminExceptionHandler}.
 */
public class AdminDomainException extends RuntimeException {

    private final AdminErrorCode code;

    public AdminDomainException(AdminErrorCode code, String message) {
        super(message);
        this.code = code;
    }

    public AdminErrorCode code() {
        return code;
    }

    public ProblemDetail toProblemDetail() {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(code.status(), getMessage());
        problem.setTitle(code.status().getReasonPhrase());
        problem.setType(code.typeUri());
        problem.setProperty("code", code.name());
        return problem;
    }

    public static AdminDomainException moderationConflict() {
        return new AdminDomainException(
                AdminErrorCode.MODERATION_CONFLICT,
                "Nội dung này đã được xử lý bởi Moderator khác. Vui lòng làm mới danh sách.");
    }

    public static AdminDomainException selfModerationForbidden() {
        return new AdminDomainException(
                AdminErrorCode.SELF_MODERATION_FORBIDDEN,
                "Kiểm duyệt viên không được phép tự duyệt hoặc từ chối công thức của chính mình.");
    }

    public static AdminDomainException staffReportRestricted() {
        return new AdminDomainException(
                AdminErrorCode.STAFF_REPORT_RESTRICTED,
                "Báo cáo liên quan đến Kiểm duyệt viên hoặc Quản trị viên chỉ do Quản trị viên xử lý.");
    }

    public static AdminDomainException notFound(String detail) {
        return new AdminDomainException(AdminErrorCode.RESOURCE_NOT_FOUND, detail);
    }

    public static AdminDomainException duplicateTaxonomyName(String detail) {
        return new AdminDomainException(AdminErrorCode.DUPLICATE_TAXONOMY_NAME, detail);
    }

    public static AdminDomainException invalidRecipeTransition(String detail) {
        return new AdminDomainException(AdminErrorCode.INVALID_RECIPE_TRANSITION, detail);
    }

    public static AdminDomainException taxonomyInUse(long referenceCount) {
        return new AdminDomainException(
                AdminErrorCode.TAXONOMY_IN_USE,
                "Không thể xóa vì đang được sử dụng bởi " + referenceCount + " công thức.");
    }

    public static AdminDomainException featuredLimitExceeded(String detail) {
        return new AdminDomainException(AdminErrorCode.FEATURED_LIMIT_EXCEEDED, detail);
    }

    public static AdminDomainException validationError(String detail) {
        return new AdminDomainException(AdminErrorCode.VALIDATION_ERROR, detail);
    }
}
