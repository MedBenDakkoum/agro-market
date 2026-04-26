package com.Shadows.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockchainResponse {
    private Long batchId;
    private String transactionHash;
    private Long blockNumber;
    private Boolean isApproved;
    
    @JsonProperty("aiProcessing")
    private Object aiProcessing;
}
