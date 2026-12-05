package com.wikicook.admin.domain;

/** Standardized rejection reason categories for recipe submissions (AD04-RejectDialog, FR-003). */
public enum RejectionReasonCategory {
    COPYRIGHT("Vi phạm bản quyền"),
    INAPPROPRIATE("Nội dung không phù hợp"),
    LOW_QUALITY("Chất lượng thấp"),
    DUPLICATE("Trùng lặp"),
    OTHER("Khác");

    private final String labelVi;

    RejectionReasonCategory(String labelVi) {
        this.labelVi = labelVi;
    }

    public String labelVi() {
        return labelVi;
    }
}
