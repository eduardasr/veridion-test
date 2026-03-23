package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.DataAnalysisDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DataAnalysisServiceTest {

    private DataAnalysisService dataAnalysisService;

    @BeforeEach
    void setUp() {
        dataAnalysisService = new DataAnalysisService();
    }

    @Test
    void runQuickAnalysis_EmptyList() {

        DataAnalysisDTO nullResult = dataAnalysisService.runQuickAnalysis(null);
        assertEquals(0, nullResult.getTotalRecords());

        DataAnalysisDTO emptyResult = dataAnalysisService.runQuickAnalysis(new ArrayList<>());
        assertEquals(0, emptyResult.getTotalRecords());
        assertEquals(0, emptyResult.getNeither());
    }

    @Test
    void runQuickAnalysis_FullLogicCheck() {
        List<WebsiteInfo> data = new ArrayList<>();

        data.add(WebsiteInfo.builder()
                .websiteName("full.com")
                .phoneNumbers(List.of("111"))
                .socialMediaLinks(List.of("fb.com"))
                .companyCommercialName("Full Corp")
                .build());

        data.add(WebsiteInfo.builder()
                .websiteName("phone.com")
                .phoneNumbers(List.of("222"))
                .companyLegalName("Phone Only LLC")
                .build());

        data.add(WebsiteInfo.builder()
                .websiteName("social.com")
                .socialMediaLinks(List.of("tw.com"))
                .build());

        data.add(WebsiteInfo.builder()
                .websiteName("empty.com")
                .build());

        DataAnalysisDTO result = dataAnalysisService.runQuickAnalysis(data);

        assertEquals(4, result.getTotalRecords(), "Total should be 4");
        assertEquals(1, result.getOnlyPhones(), "Phone count 1");
        assertEquals(1, result.getOnlySocials(), "Social count 1");
        assertEquals(1, result.getNeither(), "Misses should be 1");

    }

    @Test
    void runQuickAnalysis_NullCollections() {
        List<WebsiteInfo> data = List.of(
                WebsiteInfo.builder()
                        .websiteName("null-collections.com")
                        .phoneNumbers(null)
                        .socialMediaLinks(null)
                        .build()
        );

        DataAnalysisDTO result = dataAnalysisService.runQuickAnalysis(data);

        assertEquals(1, result.getNeither(), "Null collections should count as a 'Neither' hit");
        assertEquals(0, result.getOnlyPhones());
    }
}