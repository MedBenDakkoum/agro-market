package com.Shadows.orderservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlantData {
    private String plantName;
    private String farmer;
    private String soilQuality;
    private String pesticideLevel;
    
    @JsonProperty("aiQualityScore")
    private String aiQualityScore;
    
    private Boolean isApproved;
}
