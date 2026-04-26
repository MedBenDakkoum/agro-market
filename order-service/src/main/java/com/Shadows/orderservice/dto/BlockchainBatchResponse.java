package com.Shadows.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockchainBatchResponse {
    private Boolean success;
    private Long batchId;
    
    @JsonProperty("plantData")
    private PlantData plantData;
}
