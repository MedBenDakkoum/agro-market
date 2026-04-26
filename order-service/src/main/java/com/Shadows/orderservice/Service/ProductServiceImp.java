package com.Shadows.orderservice.Service;

import com.Shadows.orderservice.dto.BatchDataResponse;
import com.Shadows.orderservice.dto.BlockchainBatchResponse;
import com.Shadows.orderservice.dto.EnrichedProductDTO;
import com.Shadows.orderservice.dto.PlantData;
import com.Shadows.orderservice.dto.ProductDTO;
import com.Shadows.orderservice.dto.ProductRequest;
import com.Shadows.orderservice.exception.BlockchainValidationException;
import com.Shadows.orderservice.model.Category;
import com.Shadows.orderservice.model.Order;
import com.Shadows.orderservice.model.Product;
import com.Shadows.orderservice.model.ProductStatus;
import com.Shadows.orderservice.repository.OrderRepository;
import com.Shadows.orderservice.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductServiceImp implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImp.class);
    private static final Integer MINIMUM_QUALITY_SCORE = 2;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private BlockchainService blockchainService;

    @Override
    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product createProductWithBlockchainValidation(ProductRequest productRequest) {
        logger.info("Creating product with blockchain validation for batch ID: {}", productRequest.getBlockchainId());

        if (productRequest.getBlockchainId() == null) {
            throw new BlockchainValidationException("Blockchain batch ID is required");
        }

        Optional<BlockchainBatchResponse> blockchainData = blockchainService
                .getBlockchainBatchData(productRequest.getBlockchainId());

        if (!blockchainData.isPresent()) {
            throw new BlockchainValidationException(
                    "Product not found in blockchain. Invalid batch ID: " + productRequest.getBlockchainId());
        }

        BlockchainBatchResponse batchResponse = blockchainData.get();
        PlantData plantData = batchResponse.getPlantData();

        if (plantData.getIsApproved() == null || !plantData.getIsApproved()) {
            logger.warn("Product rejected: Not approved on blockchain. Batch ID: {}", productRequest.getBlockchainId());
            throw new BlockchainValidationException(
                    "Product is not approved on blockchain. Only approved products can be added.");
        }

        Integer qualityScore = parseQualityScore(plantData.getAiQualityScore());
        if (qualityScore < MINIMUM_QUALITY_SCORE) {
            logger.warn("Product rejected: Quality score {} is below minimum {}. Batch ID: {}",
                    qualityScore, MINIMUM_QUALITY_SCORE, productRequest.getBlockchainId());
            throw new BlockchainValidationException("Product quality score " + qualityScore
                    + " is below minimum requirement of " + MINIMUM_QUALITY_SCORE);
        }

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setPrice(productRequest.getPrice());
        product.setDescription(productRequest.getDescription());
        product.setQuantity(productRequest.getQuantity());
        product.setImageUrl(productRequest.getImageUrl());
        if (productRequest.getCategory() != null) {
            product.setCategory(Category.valueOf(productRequest.getCategory()));
        }
        product.setExpieryDate(productRequest.getExpieryDate());
        product.setStatus(ProductStatus.AVAILABLE);
        product.setCreatedAt(new Date(System.currentTimeMillis()));

        product.setBatchId(batchResponse.getBatchId());
        product.setSoilQuality(plantData.getSoilQuality());
        product.setPesticideLevel(plantData.getPesticideLevel());
        product.setQualityScore(qualityScore);
        product.setAddedBy(productRequest.getAddedBy());

        Product savedProduct = productRepository.save(product);
        logger.info("Product created successfully with blockchain data. Product ID: {}, Batch ID: {}",
                savedProduct.getId(), batchResponse.getBatchId());

        return savedProduct;
    }

    /**
     * Parse quality score string to integer, handling various formats
     */
    private Integer parseQualityScore(String scoreString) {
        try {
            if (scoreString == null) {
                return 0;
            }
            String cleaned = scoreString.replaceAll("[^\\d.]", "");
            Double scoreDouble = Double.parseDouble(cleaned);
            return scoreDouble.intValue();
        } catch (NumberFormatException ex) {
            logger.error("Failed to parse quality score: {}", scoreString);
            return 0;
        }
    }

    @Override
    // Récupérer tous les produits
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    // Récupérer un produit par ID
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    // Mettre à jour un produit
    public Product updateProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    @Transactional
    // Supprimer un produit par ID
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null) {
            List<Order> orders = product.getOrders();
            if (orders != null) {
                for (Order order : orders) {
                    order.getProducts().remove(product);
                    orderRepository.save(order);
                }
            }
            productRepository.deleteById(id);
        }
    }

    @Override
    public List<Product> getProductsByAddedBy(String addedBy) {
        return productRepository.findByAddedBy(addedBy);
    }

    @Override
    public Optional<ProductDTO> getEnrichedProductById(Long id) {
        return productRepository.findById(id).map(this::toEnrichedProductDTO);
    }

    @Override
    public List<ProductDTO> getAllEnrichedProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::toEnrichedProductDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<EnrichedProductDTO> getProductWithTraceability(Long productId) {
        return productRepository.findById(productId).map(this::toEnrichedProductDTOWithTraceability);
    }

    /**
     * Convert Product to ProductDTO without traceability
     */
    private ProductDTO toEnrichedProductDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setDescription(product.getDescription());
        dto.setQuantity(product.getQuantity());
        dto.setImageUrl(product.getImageUrl());
        dto.setCategory(product.getCategory());
        dto.setStatus(product.getStatus());
        dto.setAddedBy(product.getAddedBy());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setExpieryDate(product.getExpieryDate());
        dto.setBlockchainData(null);
        return dto;
    }

    /**
     * Convert Product to EnrichedProductDTO with blockchain traceability data
     */
    private EnrichedProductDTO toEnrichedProductDTOWithTraceability(Product product) {
        EnrichedProductDTO dto = new EnrichedProductDTO();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setDescription(product.getDescription());
        dto.setQuantity(product.getQuantity());
        dto.setImageUrl(product.getImageUrl());
        dto.setCategory(product.getCategory());
        dto.setStatus(product.getStatus());
        dto.setAddedBy(product.getAddedBy());
        dto.setCreatedAt(product.getCreatedAt());
        dto.setExpieryDate(product.getExpieryDate());
        dto.setBatchId(product.getBatchId());

        // Fetch blockchain data if batchId exists
        if (product.getBatchId() != null) {
            Optional<BatchDataResponse> batchData = blockchainService.getBatchById(product.getBatchId());
            if (batchData.isPresent()) {
                BatchDataResponse data = batchData.get();
                dto.setOrigin(data.getFarmer());
                dto.setPesticideLevel(data.getPesticideLevel());
                dto.setQualityScore(data.getAiQualityScore());
                dto.setIsApproved(data.getIsApproved());
                dto.setSoilQuality(data.getSoilQuality());

                // Log if not approved
                if (data.getIsApproved() != null && !data.getIsApproved()) {
                    logger.warn("Product {} has batchId {} but is not approved on blockchain",
                            product.getId(), product.getBatchId());
                }
            } else {
                logger.warn("Could not fetch blockchain data for batchId: {}", product.getBatchId());
                // Set default values when blockchain is unavailable
                setDefaultTraceabilityValues(dto);
            }
        } else {
            logger.debug("Product {} has no associated batchId", product.getId());
            setDefaultTraceabilityValues(dto);
        }

        return dto;
    }

    /**
     * Set default traceability values when blockchain API is unavailable
     */
    private void setDefaultTraceabilityValues(EnrichedProductDTO dto) {
        dto.setOrigin("Unknown");
        dto.setPesticideLevel(0.0);
        dto.setQualityScore(0.0);
        dto.setIsApproved(false);
        dto.setSoilQuality("Unknown");
    }
}
