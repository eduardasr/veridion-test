package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.DataAnalysisDTO;
import com.eduard.apitest.util.Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import static com.eduard.apitest.util.Util.downloadUrlTemplate;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExtractionService {

    private final RestClient restClient;
    private final WebsiteInfoPersistenceService persistenceService;
    private final DataRetrievalService dataRetrievalService;
    private final DataAnalysisService dataAnalysisService;

    private final Executor executorService = Executors.newFixedThreadPool(20);
    private final AtomicBoolean isJobRunning = new AtomicBoolean(false);
    private DataAnalysisDTO latestAnalysisReport;

    @Value("${com.eduard.update.url}")
    private String downloadUrl;

    @Value("${com.eduard.batch.size:50}")
    private int configBatchSize;


    /**
     * This is the main logic of the first service
     * It gets the websitelist from the csv and compares it to the records persisted
     * It will only update the data for records that ar not already persisted
     * This way we can avoid unnecessary updates
     * The remaining data will get updated in a completableFuture
     * The async running will make everything faster
     */
    public void updateWebsiteList() {

        if (!isJobRunning.compareAndSet(false, true)) {
            log.warn("An extraction job is already in progress.");
            return;
        }

        try {
            log.info("Starting extraction process...");
            String fileId = Util.extractId(downloadUrl);
            String cleanedDownloadUrl = downloadUrlTemplate + fileId;

            Resource resource = restClient.get()
                    .uri(cleanedDownloadUrl)
                    .retrieve()
                    .body(Resource.class);

            if (resource == null || !resource.exists()) return;

            Set<String> websiteList = getWebsitesListFromCSV(resource);

            Set<String> existingInDb = persistenceService.findExistingNames(websiteList);
            List<String> toScrape = websiteList.stream()
                    .filter(url -> !existingInDb.contains(url))
                    .toList();

            if (toScrape.isEmpty()) {
                log.info("Deduplication: 0 new websites found to scrape.");
                return;
            }

            log.info("Scraping {} new domains...", toScrape.size());
            List<WebsiteInfo> results = runParallelScraping(toScrape);

            // Analysis & Storage
            this.latestAnalysisReport = dataAnalysisService.runQuickAnalysis(results);
            log.info("Background job completed. Results cached for /stats.");

        } catch (Exception e) {
            log.error("Extraction pipeline failed: {}", e.getMessage(), e);
        } finally {
            isJobRunning.set(false);
        }
    }

    /**
     * This method will call the extractData method async
     * With the help of the executorService the process will run in a multithreaded mode
     * After the multithreaded call, the result will be saved
     * The save is handled synchronously and batched
     */
    private List<WebsiteInfo> runParallelScraping(List<String> urls) {
        List<CompletableFuture<WebsiteInfo>> futures = urls.stream()
                .map(url -> CompletableFuture.supplyAsync(() -> dataRetrievalService.extractData(url), executorService)
                        .orTimeout(45, TimeUnit.SECONDS) // Use native Java 9+ timeout
                        .exceptionally(ex -> new WebsiteInfo(url)))
                .toList();

        List<WebsiteInfo> results = futures.stream()
                .map(CompletableFuture::join)
                .collect(Collectors.toList());

        for (int i = 0; i < results.size(); i += configBatchSize) {
            int end = Math.min(i + configBatchSize, results.size());
            persistenceService.saveBatch(results.subList(i, end));
        }

        return results;
    }

    /**
     * This method gets all the websitenames from the CSV
     */
    private Set<String> getWebsitesListFromCSV(Resource resource) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            return reader.lines()
                    .skip(1)
                    .map(line -> line.split(",")[0].replace("\"", "").trim())
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
        } catch (Exception e) {
            throw new RuntimeException("CSV Streaming error", e);
        }
    }

    /**
     * This method will cache the last run data analysis
     * Its faster to keep the data than query the DB and do all the math at every call
     */
    public DataAnalysisDTO getLatestAnalysis() {
        return this.latestAnalysisReport;
    }

}