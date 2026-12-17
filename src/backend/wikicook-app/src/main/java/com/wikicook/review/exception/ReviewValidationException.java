package com.wikicook.review.exception;

import java.util.List;

public class ReviewValidationException extends RuntimeException {

    public record InvalidParam(String name, String reason) {
    }

    private final List<InvalidParam> invalidParams;

    public ReviewValidationException(List<InvalidParam> invalidParams) {
        super("Dữ liệu đánh giá không hợp lệ. Vui lòng kiểm tra lại các trường thông tin.");
        this.invalidParams = List.copyOf(invalidParams);
    }

    public List<InvalidParam> getInvalidParams() {
        return invalidParams;
    }
}
