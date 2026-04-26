package com.Shadows.orderservice.dto;

import com.Shadows.orderservice.model.Category;
import com.Shadows.orderservice.model.ProductStatus;
import lombok.Data;

import java.sql.Date;

@Data
public class ProductDTO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private Integer quantity;
    private String imageUrl;
    private Category category;
    private ProductStatus status;
    private String addedBy;
    private Date createdAt;
    private Date expieryDate;
    private BlockchainData blockchainData;
}