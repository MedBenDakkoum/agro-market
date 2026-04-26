package com.Shadows.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchDataResponse {
    private String plantName;
    private String farmer;
    private String soilQuality;
    private Double pesticideLevel;
    
    @JsonProperty("aiQualityScore")
    private Double aiQualityScore;
    
    private Boolean isApproved;
}
