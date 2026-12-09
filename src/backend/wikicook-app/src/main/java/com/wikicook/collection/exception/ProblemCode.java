package com.wikicook.collection.exception;

import org.springframework.http.HttpStatus;

/** The {@code code} of every problem this module answers (contracts/openapi.yaml). */
public enum ProblemCode {
    /** Unknown collection and another user's collection look the same (FR-003). */
    COLLECTION_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy bộ sưu tập"),
    RECIPE_NOT_FOUND(HttpStatus.NOT_FOUND, "Không tìm thấy công thức"),
    RECIPE_UNAVAILABLE(HttpStatus.UNPROCESSABLE_ENTITY, "Công thức này không còn khả dụng"),
    COLLECTION_NAME_INVALID(HttpStatus.BAD_REQUEST, "Tên bộ sưu tập phải có từ 1 đến 50 ký tự"),
    COLLECTION_NAME_DUPLICATE(HttpStatus.CONFLICT, "Bạn đã có bộ sưu tập tên này"),
    DEFAULT_COLLECTION_IMMUTABLE(HttpStatus.CONFLICT, "Không thể đổi tên hoặc xóa danh sách Đã lưu"),
    COLLECTION_LIMIT_REACHED(HttpStatus.UNPROCESSABLE_ENTITY, "Bạn đã có tối đa 50 bộ sưu tập"),
    COLLECTION_FULL(HttpStatus.UNPROCESSABLE_ENTITY, "Bộ sưu tập đã đầy"),
    SAVED_LIST_FULL(HttpStatus.UNPROCESSABLE_ENTITY, "Danh sách Đã lưu đã đầy"),
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ");

    private final HttpStatus status;
    private final String message;

    ProblemCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}
