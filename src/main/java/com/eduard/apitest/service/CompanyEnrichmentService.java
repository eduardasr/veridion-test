package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.CompanyMetadataDTO;
import com.eduard.apitest.repository.jpa.WebsiteInfoRepository;
import com.eduard.apitest.util.Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.eduard.apitest.util.Util.downloadUrlTemplate;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompanyEnrichmentService {

    private final RestClient restClient;
    private final WebsiteInfoRepository sqlRepository;
    private final WebsiteInfoPersistenceService persistenceService;
    private final AtomicBoolean isJobRunning = new AtomicBoolean(false);

    @Value("${com.eduard.enrichment.url}")
    private String metadataUrl;

    @Value("${com.eduard.batch.size:50}")
    private int configBatchSize;


    /**
     * This is directly called by controller
     * Cleans the URL and downloads the CSV file
     */
    @Transactional
    public void enrichCompanyData() {

        if (!isJobRunning.compareAndSet(false, true)) {
            log.warn("An extraction job is already in progress.");
            return;
        }

        String fileId = Util.extractId(metadataUrl);
        String cleanedDownloadUrl = downloadUrlTemplate + fileId;

        log.info("Starting Enrichment Phase from: {}", cleanedDownloadUrl);

        try {
            Resource resource = restClient.get()
                    .uri(cleanedDownloadUrl)
                    .retrieve()
                    .body(Resource.class);

            if (resource == null || !resource.exists()) {
                log.error("Enrichment file download failed at URL: {}", cleanedDownloadUrl);
                return;
            }

            processEnrichment(resource);

        } catch (Exception e) {
            log.error("Fatal error during enrichment: {}", e.getMessage(), e);
            throw new RuntimeException("Enrichment process failed", e);
        }
    }

    /**
     * This is the heavy logic
     * Reads the file and maps it, then will get the records from DB and updates them
     * The get is one query containing all keysets
     * The update is managed in chunks
     * Chunk value is on application.properties for fast tuning
     */
    private void processEnrichment(Resource resource) {
        Map<String, CompanyMetadataDTO> mapFromCsv = new HashMap<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            reader.readLine();

            String line;
            while ((line = reader.readLine()) != null) {
                String[] columns = line.split(",");
                if (columns.length > 0) {
                    String domain = columns[0].trim();

                    mapFromCsv.put(domain, CompanyMetadataDTO.builder()
                            .domain(domain)
                            .commercialName(columns.length > 1 ? columns[1].trim() : "")
                            .legalName(columns.length > 2 ? columns[2].trim() : "")
                            .allNames(columns.length > 3 ? columns[3].trim() : "")
                            .build());
                }
            }
        } catch (Exception e) {
            log.error("Error reading enrichment CSV: {}", e.getMessage());
            return;
        }

        if (mapFromCsv.isEmpty()) {
            log.warn("Enrichment CSV was empty. No processing performed.");
            return;
        }

        log.info("CSV parsed. Bulk querying database for {} domains.", mapFromCsv.size());

        List<WebsiteInfo> recordsToUpdate = sqlRepository.findAllById(mapFromCsv.keySet());

        List<WebsiteInfo> updateBuffer = new ArrayList<>();

        for (WebsiteInfo dbRecord : recordsToUpdate) {

            CompanyMetadataDTO metadata = mapFromCsv.get(dbRecord.getWebsiteName());

            if (metadata != null) {
                dbRecord.setCompanyCommercialName(metadata.getCommercialName());
                dbRecord.setCompanyLegalName(metadata.getLegalName());
                dbRecord.setCompanyAllAvailableNames(metadata.getAllNames());

                updateBuffer.add(dbRecord);
            }

            if (updateBuffer.size() >= configBatchSize) {
                persistenceService.saveBatch(new ArrayList<>(updateBuffer));
                updateBuffer.clear();
            }
        }

        if (!updateBuffer.isEmpty()) {
            persistenceService.saveBatch(updateBuffer);
        }

        log.info("Enrichment successfully processed {} updates.", recordsToUpdate.size());
    }
}