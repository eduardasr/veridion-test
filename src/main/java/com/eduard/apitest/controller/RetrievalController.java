package com.eduard.apitest.controller;

import com.eduard.apitest.service.RetrievalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/retrieval")
public class RetrievalController {

    @Autowired
    RetrievalService retrievalService;

    @GetMapping("/getText")
    public ResponseEntity<String> retrieveText(@RequestParam String url){

        String text = retrievalService.retrieveInfo(url);

        if(text == null || text.isEmpty()){
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(text);
    }

}
