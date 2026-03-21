package com.eduard.apitest.controller;


import com.eduard.apitest.model.WebsiteInfoDTO;
import com.eduard.apitest.service.ExtractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/extract")
@Slf4j
public class DataExtractController {

    @Autowired
    ExtractionService extractionService;

    @GetMapping("/updateCompanies")
    public ResponseEntity<List<WebsiteInfoDTO>> updateCompanies(){

        log.debug("Inside /updateCompanies controller");

        try {
            List<WebsiteInfoDTO> websites = extractionService.updateWebsiteList();

            if (websites.isEmpty()) {
                log.error("updateCompanies response body is empty");
                return ResponseEntity.noContent().build();
            }

            log.debug("exit /updateCompanies controller");
            return ResponseEntity.ok(websites);
        } catch (Exception e) {
            return ResponseEntity.badRequest().header("Error-Message", e.getMessage()).build();
        }
    }

}
