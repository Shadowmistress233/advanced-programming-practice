package com.csu.campusloop.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class DonationApplyDTO {

    @NotNull
    private Integer itemId;
    @NotNull
    private Integer clubId;
    @Size(max = 255)
    private String remark;

    public Integer getItemId() { return itemId; }
    public void setItemId(Integer itemId) { this.itemId = itemId; }

    public Integer getClubId() { return clubId; }
    public void setClubId(Integer clubId) { this.clubId = clubId; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    @Override
    public String toString() {
        return "DonationApplyDTO{itemId=" + itemId
                + ", clubId=" + clubId
                + '}';
    }
}
