package com.xch.myblog.dto.problem;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public class ProblemStatusUpdateRequest {
    @Min(0)
    @Max(2)
    private int status;

    @Size(max = 255)
    private String note;

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

