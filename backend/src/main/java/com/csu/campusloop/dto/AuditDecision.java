package com.csu.campusloop.dto;

import java.util.List;
import jakarta.validation.constraints.*;

public class AuditDecision {
    @NotEmpty
    private List<@NotNull @Positive Integer> itemIds;

    @NotNull
    private Boolean pass;

    @Size(max = 255)
    private String reason;

    public List<Integer> getItemIds() { return itemIds; }
    public void setItemIds(List<Integer> itemIds) { this.itemIds = itemIds; }

    public Boolean getPass() { return pass; }
    public void setPass(Boolean pass) { this.pass = pass; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
}
