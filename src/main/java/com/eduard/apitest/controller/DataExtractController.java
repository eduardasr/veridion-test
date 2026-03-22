package com.eduard.apitest.controller;

import com.eduard.apitest.model.DataAnalysisDTO;
import com.eduard.apitest.service.CompanyEnrichmentService;
import com.eduard.apitest.service.ExtractionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.CompletableFuture;

/**
 * Controller for managing the Data Extraction and Enrichment
 * Designed with a non-blocking asynchronous flow to handle large datasets without blocks.
 */
@RestController
@RequestMapping("/api/extract")
@Slf4j
@RequiredArgsConstructor
public class DataExtractController {

    private final ExtractionService extractionService;
    private final CompanyEnrichmentService enrichmentService;

    /**
     * Async call to manage the heavy process on background
     * It will take the data from the first CSV and trigger the data extraction
     */
    @PostMapping("/updateCompanies")
    public ResponseEntity<String> updateCompanies() {
        log.info("API Call: /updateCompanies - Triggering Async Update");

        CompletableFuture.runAsync(extractionService::updateWebsiteList)
                .exceptionally(ex -> {
                    log.error("Async extraction task crashed before completion: {}", ex.getMessage());
                    return null;
                });

        return ResponseEntity.accepted()
                .body("Extraction process started async.");
    }

    /**
     * Coverage check
     */
    @GetMapping("/stats")
    public ResponseEntity<DataAnalysisDTO> getLatestStats() {
        log.info("API Call: /stats - Retrieving latest cached report");

        DataAnalysisDTO report = extractionService.getLatestAnalysis();

        if (report == null) {
            log.warn("Stats requested but no report available yet.");
            return ResponseEntity.ok(DataAnalysisDTO.builder()
                    .totalRecords(0)
                    .recordsWithoutAnyScrapedData(0)
                    .build());
        }

        return ResponseEntity.ok(report);
    }

    /**
     * Enrichment process is the update from the second CSV
     * It`s async and the process is similar to the updateCompanies
     */
    @PostMapping("/enrichNames")
    public ResponseEntity<String> enrichNames() {
        log.info("API Call: /enrichNames - Starting Async Enrichment");

        CompletableFuture.runAsync(enrichmentService::enrichCompanyData)
                .exceptionally(ex -> {
                    log.error("Async enrichment failed: {}", ex.getMessage());
                    return null;
                });

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Enrichment process started. The data merge is running in the background.");
    }
}