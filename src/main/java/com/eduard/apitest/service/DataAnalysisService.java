package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.DataAnalysisDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DataAnalysisService {


    /**
     * This method returns a DTO object containing different sums
     * It counts records containing one/all/no columns
     */
    public DataAnalysisDTO runQuickAnalysis(List<WebsiteInfo> data) {
        if (data == null || data.isEmpty()) {
            log.warn("Analysis skipped: No data records found.");
            return DataAnalysisDTO.builder()
                    .totalRecords(0)
                    .recordsWithoutAnyScrapedData(0)
                    .build();
        }

        int total = data.size();
        int both = 0;
        int onlyPhones = 0;
        int onlySocials = 0;
        int neither = 0;
        int enrichedWithNames = 0;

        for (WebsiteInfo site : data) {
            boolean hasPhones = site.getPhoneNumbers() != null && !site.getPhoneNumbers().isEmpty();
            boolean hasSocials = site.getSocialMediaLinks() != null && !site.getSocialMediaLinks().isEmpty();

            boolean isEnriched = (site.getCompanyCommercialName() != null && !site.getCompanyCommercialName().isBlank()) ||
                    (site.getCompanyLegalName() != null && !site.getCompanyLegalName().isBlank());

            if (isEnriched) enrichedWithNames++;

            if (hasPhones && hasSocials) {
                both++;
            } else if (hasPhones) {
                onlyPhones++;
            } else if (hasSocials) {
                onlySocials++;
            } else {
                neither++;
            }
        }

        double coverage = ((double) (total - neither) / total) * 100;
        double enrichmentRate = ((double) enrichedWithNames / total) * 100;

        log.info("=========================================");
        log.info("   DATA EXTRACTION & ENRICHMENT REPORT   ");
        log.info("=========================================");
        log.info("Total Records in System    : {}", total);
        log.info("Scraping Coverage          : {}%", String.format("%.2f", coverage));
        log.info("Enrichment Fill Rate       : {}%", String.format("%.2f", enrichmentRate));
        log.info("-----------------------------------------");
        log.info("Records with Official Names: {}", enrichedWithNames);
        log.info("Records with Phone Numbers : {}", (both + onlyPhones));
        log.info("Records with Social Links  : {}", (both + onlySocials));
        log.info("Zero Scraped Data Found    : {}", neither);
        log.info("=========================================");

        return DataAnalysisDTO.builder()
                .totalRecords(total)
                .recordsWithoutAnyScrapedData(neither)
                .recordsWithPhone(both + onlyPhones)
                .recordsWithSocial(both + onlySocials)
                .build();
    }
}