package com.eduard.apitest.controller;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.service.DataRetrievalService;
import com.eduard.apitest.service.WebsiteInfoPersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/retrieval")
@RequiredArgsConstructor
public class RetrievalController {

    private final DataRetrievalService dataRetrievalService;
    private final WebsiteInfoPersistenceService persistenceService;

    /**
     * Get the text from the URL
     * just for testing purposes
     */
    @GetMapping("/getText")
    public ResponseEntity<String> retrieveText(@RequestParam String url) {
        log.debug("Debug request: Scrape raw text for {}", url);

        Document document = dataRetrievalService.retrieveInfo(url);

        if (document == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(document.text());
    }

    /**
     * Returns the list of all website names
     * for testing aswell
     */
    @GetMapping("/companies/ids")
    public ResponseEntity<List<String>> getAllCompanyDomains() {
        List<String> domains = persistenceService.findAllWebsiteNames();
        return domains.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(domains);
    }

    /**
     * Returns a paginated list of full WebsiteInfo records
     */
    @GetMapping("/companies")
    public ResponseEntity<Page<WebsiteInfo>> getAllCompanies(
            @PageableDefault(size = 20, sort = "websiteName") Pageable pageable) {

        Page<WebsiteInfo> companies = persistenceService.findAll(pageable);
        return companies.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(companies);
    }

    /**
     * Delete all data from DB and from elasticSearch
     * for testing aswell
     */
    @DeleteMapping("/all")
    public ResponseEntity<Void> deleteAll() {
        log.warn("Deleting all data");
        persistenceService.deleteAll();
        return ResponseEntity.noContent().build();
    }
}