package com.eduard.apitest.controller;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.service.DataRetrievalService;
import com.eduard.apitest.service.WebsiteInfoPersistenceService;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/retrieval")
public class RetrievalController {

    @Autowired
    DataRetrievalService dataRetrievalService;

    @Autowired
    WebsiteInfoPersistenceService persistenceService;

    @GetMapping("/getText")
    public ResponseEntity<String> retrieveText(@RequestParam String url){

        Document document = dataRetrievalService.retrieveInfo(url);
        String text = document.text();

        if(document == null || document.text().isEmpty()){
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(text);
    }


    @GetMapping("/getAllCompaniesLight")
    public ResponseEntity<List<String>> getAllCompaniesLight(){

        List<String> getCompanyNames = persistenceService.getAllRecordsLight();

        if(getCompanyNames == null || getCompanyNames.isEmpty()) {
            log.error("No records have been found");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(getCompanyNames);

    }

    @GetMapping("/getAllCompanies")
    public ResponseEntity<Page<WebsiteInfo>> getAllCompaniesLight(
            @PageableDefault(size = 20, sort = "websiteName") Pageable pageable){

        Page<WebsiteInfo> getCompanyNames = persistenceService.getAllRecords(pageable);

        if(getCompanyNames == null || getCompanyNames.isEmpty()){
            log.error("No records have been found");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(getCompanyNames);

    }

    @GetMapping("/deleteAll")
    public ResponseEntity<String> deleteAll(){
        persistenceService.deleteAll();
        return ResponseEntity.ok("Deleted");
    }
}
