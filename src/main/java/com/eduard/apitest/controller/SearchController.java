package com.eduard.apitest.controller;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
@Slf4j
public class SearchController {

    private final SearchService searchService;

    /**
     * This is for the find best match requirement
     */
    @GetMapping("/match")
    public ResponseEntity<WebsiteInfoSearch> findBestMatch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String website,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String facebook) {

        if (isQueryEmpty(name, website, phone, facebook)) {
            log.warn("Match requested with no parameters.");
            return ResponseEntity.badRequest().build();
        }

        log.info("Attempting match for Name: [{}], Domain: [{}]", name, website);

        return searchService.findBestMatch(name, website, phone, facebook)
                .map(record -> {
                    log.info("Match found: {} (Domain: {})", record.getCommercialName(), record.getWebsiteName());
                    return ResponseEntity.ok(record);
                })
                .orElseGet(() -> {
                    log.warn("No match found in Elasticsearch for provided criteria.");
                    return ResponseEntity.notFound().build();
                });
    }

    /**
     * Fuzzy elastic search
     * Returns a list of results from the input
     * As a general search it looks for the input in more fields
     * Its using boosters and a prefix search aswell
     */
    @GetMapping
    public ResponseEntity<List<WebsiteInfoSearch>> search(@RequestParam String query) {
        log.debug("General search query: {}", query);

        List<WebsiteInfoSearch> results = searchService.generalSearch(query);

        if (results.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(results);
    }

    private boolean isQueryEmpty(String name, String website, String phone, String facebook) {
        return (name == null || name.isBlank()) &&
                (website == null || website.isBlank()) &&
                (phone == null || phone.isBlank()) &&
                (facebook == null || facebook.isBlank());
    }
}