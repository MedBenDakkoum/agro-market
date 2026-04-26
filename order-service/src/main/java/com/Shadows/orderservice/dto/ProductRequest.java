package com.Shadows.orderservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private Integer quantity;
    private String imageUrl;
    private String category;
    private Date expieryDate;
    private Long blockchainId;
    private String addedBy;
}
