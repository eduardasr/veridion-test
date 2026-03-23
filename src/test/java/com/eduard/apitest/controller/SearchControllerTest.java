package com.eduard.apitest.controller;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.service.SearchService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SearchController.class)
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SearchService searchService;

    @Test
    void findBestMatch_ShouldReturnRecord() throws Exception {

        WebsiteInfoSearch mockMatch = WebsiteInfoSearch.builder()
                .websiteName("apple.com")
                .commercialName("Apple Inc.")
                .build();

        when(searchService.findBestMatch(any(), any(), any(), any()))
                .thenReturn(Optional.of(mockMatch));

        mockMvc.perform(get("/api/search/match")
                        .param("name", "Apple")
                        .param("website", "apple.com"))
                .andExpect(status().isOk()) // This will now receive 200 instead of 404
                .andExpect(jsonPath("$.websiteName").value("apple.com"))
                .andExpect(jsonPath("$.commercialName").value("Apple Inc."));
    }

    @Test
    void findBestMatch_ShouldReturnNotFound() throws Exception {
        when(searchService.findBestMatch(anyString(), anyString(), anyString(), anyString()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get("/api/search/match")
                        .param("name", "Unknown Corp"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findBestMatch_ShouldReturnBadRequest_WhenParamsEmpty() throws Exception {
        mockMvc.perform(get("/api/search/match")
                        .param("name", "")
                        .param("website", "   ")) // Testing whitespace too
                .andExpect(status().isBadRequest());
    }

    @Test
    void search_ShouldReturnList() throws Exception {
        List<WebsiteInfoSearch> results = List.of(
                WebsiteInfoSearch.builder().websiteName("google.com").build(),
                WebsiteInfoSearch.builder().websiteName("google.it").build()
        );

        when(searchService.generalSearch("google")).thenReturn(results);

        mockMvc.perform(get("/api/search")
                        .param("query", "google"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].websiteName").value("google.com"));
    }

    @Test
    void search_ShouldReturnNoContent_WhenEmpty() throws Exception {
        when(searchService.generalSearch(anyString())).thenReturn(List.of());

        mockMvc.perform(get("/api/search")
                        .param("query", "nonexistent"))
                .andExpect(status().isNoContent());
    }
}