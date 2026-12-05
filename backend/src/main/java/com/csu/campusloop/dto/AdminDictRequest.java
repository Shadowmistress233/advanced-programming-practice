package com.csu.campusloop.dto;

import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.constraints.NotBlank;

public class AdminDictRequest {
    @NotBlank
    private String op;

    private ObjectNode payload;

    public String getOp() { return op; }
    public void setOp(String op) { this.op = op; }

    public ObjectNode getPayload() { return payload; }
    public void setPayload(ObjectNode payload) { this.payload = payload; }
}
