package com.manacommunity.operations.mw.dto;

import lombok.Data;

@Data
public class ApplyToListingRequest {
    private Long passportId;
    private String workerNote;
}
