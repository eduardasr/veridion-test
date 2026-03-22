package com.eduard.apitest.controller;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping
    public ResponseEntity<List<WebsiteInfoSearch>> search(@RequestParam String search) {
        return ResponseEntity.ok(searchService.elasticSearch(search));
    }
}