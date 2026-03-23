package com.eduard.apitest.service;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.repository.elastic.WebsiteInfoSearchRepository;
import com.eduard.apitest.repository.jpa.WebsiteInfoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebsiteInfoPersistenceServiceTest {

    @Mock
    private WebsiteInfoRepository jpaRepository;

    @Mock
    private WebsiteInfoSearchRepository searchRepository;

    @InjectMocks
    private WebsiteInfoPersistenceService persistenceService;

    @Test
    void saveBatch_ShouldSyncBothRepositories() {

        WebsiteInfo entity = WebsiteInfo.builder()
                .websiteName("example.com")
                .companyCommercialName("Example Corp")
                .phoneNumbers(List.of("12345"))
                .build();
        List<WebsiteInfo> batch = List.of(entity);

        when(jpaRepository.saveAll(anyList())).thenReturn(batch);

        persistenceService.saveBatch(batch);

        verify(jpaRepository, times(1)).saveAll(batch);

        ArgumentCaptor<List<WebsiteInfoSearch>> captor = ArgumentCaptor.forClass(List.class);
        verify(searchRepository, times(1)).saveAll(captor.capture());

        List<WebsiteInfoSearch> capturedSearchModels = captor.getValue();
        assertEquals(1, capturedSearchModels.size());
        assertEquals("example.com", capturedSearchModels.get(0).getWebsiteName());
        assertEquals("Example Corp", capturedSearchModels.get(0).getCommercialName());
    }

    @Test
    void save_ShouldSyncSingleRecord() {
        WebsiteInfo entity = new WebsiteInfo("single.com");
        when(jpaRepository.save(any(WebsiteInfo.class))).thenReturn(entity);

        persistenceService.save(entity);

        verify(jpaRepository).save(entity);
        verify(searchRepository).save(any(WebsiteInfoSearch.class));
    }

    @Test
    void deleteAll_ShouldClearBoth() {
        persistenceService.deleteAll();

        verify(jpaRepository, times(1)).deleteAll();
        verify(searchRepository, times(1)).deleteAll();
    }

    @Test
    void saveBatch_EmptyList_DoesNothing() {
        persistenceService.saveBatch(List.of());

        verifyNoInteractions(jpaRepository);
        verifyNoInteractions(searchRepository);
    }
}