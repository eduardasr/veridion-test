package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.DataAnalysisDTO;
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

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExtractionServiceTest {

    @Mock
    private RestClient restClient;
    @Mock
    private WebsiteInfoPersistenceService persistenceService;
    @Mock
    private DataRetrievalService dataRetrievalService;
    @Mock
    private DataAnalysisService dataAnalysisService;

    @InjectMocks
    private ExtractionService extractionService;

    @BeforeEach
    void setUp() {

        String fakeDriveUrl = "https://docs.google.com/spreadsheets/d/1BxiMVs0XRA5nFMdKvXdBZjgmUUqptlbs74OgvE2upms/edit";

        ReflectionTestUtils.setField(extractionService, "downloadUrl", fakeDriveUrl);
        ReflectionTestUtils.setField(extractionService, "configBatchSize", 2);
    }

    @Test
    void updateWebsiteList_DeduplicationLogic() {

        String csv = "domain\nold-site.com\nnew-site.com";
        Resource resource = new ByteArrayResource(csv.getBytes());

        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Resource.class)).thenReturn(resource);

        when(persistenceService.findExistingNames(anySet())).thenReturn(Set.of("old-site.com"));

        when(dataRetrievalService.extractData("new-site.com"))
                .thenReturn(WebsiteInfo.builder().websiteName("new-site.com").build());

        when(dataAnalysisService.runQuickAnalysis(anyList())).thenReturn(DataAnalysisDTO.builder().totalRecords(1).build());

        extractionService.updateWebsiteList();

        verify(dataRetrievalService, times(1)).extractData("new-site.com");
        verify(dataRetrievalService, never()).extractData("old-site.com");
        verify(persistenceService, times(1)).saveBatch(anyList());
    }

    @Test
    void updateWebsiteList_BatchingLogic() {
        String csv = "domain\nsite1.com\nsite2.com\nsite3.com";
        Resource resource = new ByteArrayResource(csv.getBytes());
        setupRestClientMock(resource);

        when(persistenceService.findExistingNames(anySet())).thenReturn(Collections.emptySet());
        when(dataRetrievalService.extractData(anyString())).thenReturn(new WebsiteInfo("site"));

        extractionService.updateWebsiteList();

        verify(persistenceService, times(2)).saveBatch(anyList());
    }

    @Test
    void updateWebsiteList_LockingLogic() {
        assertDoesNotThrow(() -> extractionService.updateWebsiteList());
    }

    private void setupRestClientMock(Resource resource) {
        RestClient.RequestHeadersUriSpec uriSpec = mock(RestClient.RequestHeadersUriSpec.class);
        RestClient.RequestHeadersSpec headersSpec = mock(RestClient.RequestHeadersSpec.class);
        RestClient.ResponseSpec responseSpec = mock(RestClient.ResponseSpec.class);
        when(restClient.get()).thenReturn(uriSpec);
        when(uriSpec.uri(anyString())).thenReturn(headersSpec);
        when(headersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.body(Resource.class)).thenReturn(resource);
    }
}