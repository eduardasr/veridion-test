package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.repository.jpa.WebsiteInfoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyEnrichmentServiceTest {

    @Mock
    private RestClient restClient;

    @Mock
    private WebsiteInfoRepository sqlRepository;

    @Mock
    private WebsiteInfoPersistenceService persistenceService;

    @InjectMocks
    private CompanyEnrichmentService enrichmentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(enrichmentService, "metadataUrl", "https://docs.google.com/spreadsheets/d/test-id/export");
        ReflectionTestUtils.setField(enrichmentService, "configBatchSize", 50);
    }

    @Test
    void enrichCompanyData_Success() throws Exception {
        // 1. Setup Mock CSV Content
        String csvContent = "domain,commercial_name,legal_name,all_names\n" +
                "google.com,Google,Google LLC,Google All";
        Resource resource = new ByteArrayResource(csvContent.getBytes());

        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);

        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Resource.class)).thenReturn(resource);

        WebsiteInfo existingRecord = new WebsiteInfo("google.com");
        when(sqlRepository.findAllById(anySet())).thenReturn(List.of(existingRecord));

        enrichmentService.enrichCompanyData();

        verify(persistenceService, times(1)).saveBatch(anyList());

        assert existingRecord.getCompanyCommercialName().equals("Google");
        assert existingRecord.getCompanyLegalName().equals("Google LLC");
    }

    @Test
    void enrichCompanyData_EmptyCsv() throws Exception {

        String csvContent = "domain,commercial_name,legal_name,all_names";
        Resource resource = new ByteArrayResource(csvContent.getBytes());

        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Resource.class)).thenReturn(resource);

        enrichmentService.enrichCompanyData();

        verify(sqlRepository, never()).findAllById(any());
        verify(persistenceService, never()).saveBatch(any());
    }
}