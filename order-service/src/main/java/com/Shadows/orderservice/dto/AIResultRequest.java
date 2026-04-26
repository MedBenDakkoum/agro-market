package com.Shadows.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIResultRequest {
    private Double riskScore;
    private String riskBand;
    private Double confidence;
    private Map<String, Object> subScores;
}
