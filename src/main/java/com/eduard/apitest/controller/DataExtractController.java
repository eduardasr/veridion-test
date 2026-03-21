package com.eduard.apitest.controller;


import com.eduard.apitest.model.ExtractionDTO;
import com.eduard.apitest.service.ExtractionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/extract")
public class DataExtractController {

    @Autowired
    ExtractionService extractionService;

    @GetMapping("/getCompanies")
    public ResponseEntity<Set<String>> getCompanyList(){
        try {
            Set<String> websites = extractionService.updateWebsiteList();

            if (websites.isEmpty()) {
                return ResponseEntity.noContent().build();
            }

            return ResponseEntity.ok(websites);
        } catch (Exception e) {
            return ResponseEntity.badRequest().header("Error-Message", e.getMessage()).build();
        }
    }

}
