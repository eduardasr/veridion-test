package com.eduard.apitest.controller;

import com.eduard.apitest.model.DataAnalysisDTO;
import com.eduard.apitest.service.CompanyEnrichmentService;
import com.eduard.apitest.service.ExtractionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DataExtractController.class)
@ImportAutoConfiguration(exclude = {
        org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class,
        org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class
})
class DataExtractControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ExtractionService extractionService;

    @MockBean
    private CompanyEnrichmentService enrichmentService;

    @Test
    void updateCompanies_ShouldReturnAccepted() throws Exception {
        mockMvc.perform(post("/api/extract/updateCompanies"))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Extraction process started async."));

        verify(extractionService, timeout(1000)).updateWebsiteList();
    }

    @Test
    void getLatestStats_ShouldReturnReport() throws Exception {
        // Arrange: Matching the new 4-bucket logic
        DataAnalysisDTO mockReport = DataAnalysisDTO.builder()
                .totalRecords(100)
                .bothPhoneAndSocial(30)
                .onlyPhones(20)
                .onlySocials(40)
                .neither(10)
                .build();

        when(extractionService.getLatestAnalysis()).thenReturn(mockReport);

        // Act & Assert
        mockMvc.perform(get("/api/extract/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(100))
                .andExpect(jsonPath("$.bothPhoneAndSocial").value(30))
                .andExpect(jsonPath("$.onlyPhones").value(20))
                .andExpect(jsonPath("$.onlySocials").value(40))
                .andExpect(jsonPath("$.neither").value(10));
    }

    @Test
    void getLatestStats_ShouldReturnEmptyWhenNull() throws Exception {
        // When the service has no data, it returns a 0-filled DTO or null
        when(extractionService.getLatestAnalysis()).thenReturn(
                DataAnalysisDTO.builder().totalRecords(0).neither(0).build()
        );

        mockMvc.perform(get("/api/extract/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRecords").value(0));
    }

    @Test
    void enrichNames_ShouldReturnAccepted() throws Exception {
        mockMvc.perform(post("/api/extract/enrichNames"))
                .andExpect(status().isAccepted())
                .andExpect(content().string(containsString("Enrichment process started")));

        verify(enrichmentService, timeout(1000)).enrichCompanyData();
    }
}