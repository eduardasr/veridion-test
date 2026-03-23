package com.eduard.apitest.controller;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.service.DataRetrievalService;
import com.eduard.apitest.service.WebsiteInfoPersistenceService;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RetrievalController.class)
class RetrievalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DataRetrievalService dataRetrievalService;

    @MockBean
    private WebsiteInfoPersistenceService persistenceService;

    @Test
    void retrieveText_ShouldReturnText() throws Exception {
        String html = "<html><body>Hello World</body></html>";
        Document doc = Jsoup.parse(html);

        when(dataRetrievalService.retrieveInfo("test.com")).thenReturn(doc);

        mockMvc.perform(get("/api/retrieval/getText")
                        .param("url", "test.com"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello World"));
    }

    @Test
    void retrieveText_ShouldReturnNotFound() throws Exception {
        when(dataRetrievalService.retrieveInfo(anyString())).thenReturn(null);

        mockMvc.perform(get("/api/retrieval/getText")
                        .param("url", "invalid-site.com"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllCompanyDomains_ShouldReturnList() throws Exception {
        List<String> mockIds = List.of("google.com", "apple.com");
        when(persistenceService.findAllWebsiteNames()).thenReturn(mockIds);

        mockMvc.perform(get("/api/retrieval/companies/ids"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0]").value("google.com"));
    }

    @Test
    void getAllCompanies_ShouldReturnPagedResults() throws Exception {
        WebsiteInfo info = WebsiteInfo.builder().websiteName("test.com").build();
        Page<WebsiteInfo> page = new PageImpl<>(List.of(info), PageRequest.of(0, 20), 1);

        when(persistenceService.findAll(any())).thenReturn(page);

        mockMvc.perform(get("/api/retrieval/companies")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].websiteName").value("test.com"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void deleteAll_ShouldReturnNoContent() throws Exception {
        doNothing().when(persistenceService).deleteAll();

        mockMvc.perform(delete("/api/retrieval/all"))
                .andExpect(status().isNoContent());

        verify(persistenceService, times(1)).deleteAll();
    }
}