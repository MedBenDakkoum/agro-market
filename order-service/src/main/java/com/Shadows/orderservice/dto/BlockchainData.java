package com.Shadows.orderservice.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class BlockchainData {
    private String origin;
    private Double pesticideLevel;
    private Instant timestamp;
    private Double trustScore;
}