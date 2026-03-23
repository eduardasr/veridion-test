package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.DataAnalysisDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class DataAnalysisService {

    public DataAnalysisDTO runQuickAnalysis(List<WebsiteInfo> data) {
        if (data == null || data.isEmpty()) {
            log.warn("Analysis skipped: No data records found.");
            return DataAnalysisDTO.builder().totalRecords(0).build();
        }

        int total = data.size();
        int both = 0;
        int onlyPhones = 0;
        int onlySocials = 0;
        int neither = 0;
        int enrichedWithNames = 0;

        for (WebsiteInfo site : data) {
            // Check existence and content
            boolean hasPhones = site.getPhoneNumbers() != null && !site.getPhoneNumbers().isEmpty();
            boolean hasSocials = site.getSocialMediaLinks() != null && !site.getSocialMediaLinks().isEmpty();

            boolean isEnriched = (site.getCompanyCommercialName() != null && !site.getCompanyCommercialName().isBlank()) ||
                    (site.getCompanyLegalName() != null && !site.getCompanyLegalName().isBlank());

            if (isEnriched) enrichedWithNames++;

            // Precise bucket logic
            if (hasPhones && hasSocials) {
                both++;
            } else if (hasPhones) {
                onlyPhones++; // Has phones, but NO socials
            } else if (hasSocials) {
                onlySocials++; // Has socials, but NO phones
            } else {
                neither++; // Has neither
            }
        }

        log.info("=========================================");
        log.info("   DATA EXTRACTION ANALYSIS REPORT      ");
        log.info("=========================================");
        log.info("Total Websites Analyzed    : {}", total);
        log.info("Websites (Both)            : {}", both);
        log.info("Websites (Only Phones)     : {}", onlyPhones);
        log.info("Websites (Only Socials)    : {}", onlySocials);
        log.info("Websites (Empty/Neither)   : {}", neither);
        log.info("=========================================");

        return DataAnalysisDTO.builder()
                .totalRecords(total)
                .bothPhoneAndSocial(both)
                .onlyPhones(onlyPhones)
                .onlySocials(onlySocials)
                .neither(neither)
                .build();
    }
}