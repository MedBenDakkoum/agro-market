package com.Shadows.orderservice.Service;

import com.Shadows.orderservice.dto.AIResultRequest;
import com.Shadows.orderservice.dto.BatchDataResponse;
import com.Shadows.orderservice.dto.BlockchainResponse;
import com.Shadows.orderservice.dto.BlockchainBatchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.Optional;

@Service
public class BlockchainService {

    private static final Logger logger = LoggerFactory.getLogger(BlockchainService.class);
    
    private final RestTemplate restTemplate;
    private final String blockchainApiBaseUrl;

    public BlockchainService(RestTemplateBuilder restTemplateBuilder,
                             @Value("${blockchain.api.base-url:http://localhost:3001/api/blockchain}") String blockchainApiBaseUrl) {
        this.restTemplate = restTemplateBuilder
                .setConnectTimeout(Duration.ofSeconds(5))
                .setReadTimeout(Duration.ofSeconds(5))
                .build();
        this.blockchainApiBaseUrl = blockchainApiBaseUrl;
    }

    /**
     * Process AI result and register plant batch on blockchain
     */
    public Optional<BlockchainResponse> processAIResult(AIResultRequest request) {
        String url = blockchainApiBaseUrl + "/process-ai-result";
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<AIResultRequest> entity = new HttpEntity<>(request, headers);
            
            BlockchainResponse response = restTemplate.postForObject(url, entity, BlockchainResponse.class);
            logger.info("Successfully processed AI result. Batch ID: {}", response != null ? response.getBatchId() : null);
            return Optional.ofNullable(response);
        } catch (RestClientException ex) {
            logger.error("Error processing AI result on blockchain API: {}", ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Get batch data and plant traceability information by batch ID
     */
    public Optional<BatchDataResponse> getBatchById(Long batchId) {
        String url = blockchainApiBaseUrl + "/batch/" + batchId;
        try {
            BatchDataResponse response = restTemplate.getForObject(url, BatchDataResponse.class);
            logger.info("Successfully retrieved batch data for batch ID: {}", batchId);
            return Optional.ofNullable(response);
        } catch (RestClientException ex) {
            logger.error("Error retrieving batch {} from blockchain API: {}", batchId, ex.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Get batch data from blockchain for product validation
     * API endpoint: GET /batch/{batchId}
     */
    public Optional<BlockchainBatchResponse> getBlockchainBatchData(Long batchId) {
        String url = blockchainApiBaseUrl + "/batch/" + batchId;
        try {
            BlockchainBatchResponse response = restTemplate.getForObject(url, BlockchainBatchResponse.class);
            if (response != null && response.getSuccess()) {
                logger.info("Successfully retrieved blockchain batch data for ID: {}", batchId);
                return Optional.of(response);
            } else {
                logger.warn("Blockchain API returned false success for batch ID: {}", batchId);
                return Optional.empty();
            }
        } catch (RestClientException ex) {
            logger.error("Error retrieving blockchain batch {} ({}): {}", batchId, url, ex.getMessage());
            return Optional.empty();
        } catch (Exception ex) {
            logger.error("Unexpected error retrieving blockchain batch {}: {}", batchId, ex.getMessage());
            return Optional.empty();
        }
    }
}