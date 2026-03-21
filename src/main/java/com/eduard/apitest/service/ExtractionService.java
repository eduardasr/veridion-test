package com.eduard.apitest.service;


import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.ExtractionDTO;
import com.eduard.apitest.repository.WebsiteInfoRepository;
import com.eduard.apitest.util.Util;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.eduard.apitest.util.Util.downloadUrlTemplate;

@Service
public class ExtractionService {

    private final RestClient restClient;
    private final WebsiteInfoRepository repository;

    @Value("${com.eduard.update.url}")
    private String downloadUrl;

    //this will update the list in a DB
    public Set<String> updateWebsiteList(){

        String fileId = Util.extractId(downloadUrl); // get only the fileid from the full url
        String cleanedDownloadUrl = downloadUrlTemplate + fileId;  // transform it in a download url

        // callout to the url to download the file
        Resource resource = restClient.get()
                .uri(cleanedDownloadUrl)
                .retrieve()
                .body(Resource.class);

        List<ExtractionDTO> websiteListDTO = getWebsitesListFromCSV(resource); //basic stream

        //maybe its a waste to stream the data twice but for now i need the different cast
        Set<String> websiteList= websiteListDTO.stream()
                .map(ExtractionDTO::getWebsite).collect(Collectors.toSet());


        Set<String> savedWebsites = checkForDuplicatesAndSave(websiteList);

        return savedWebsites;
    }


    List<ExtractionDTO> getWebsitesListFromCSV (Resource resource){
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream())
        )) {
            return reader.lines()
                    .skip(1) // skip the header
                    .map(line -> {
                        String[] fields = line.split(","); // this is in case another column is added to the csv
                        return new ExtractionDTO(fields[0]);
                    })
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse CSV file", e);
        }
    }


    Set<String> checkForDuplicatesAndSave(Set<String> websiteList){

        // get from db all the records that are in csv
        Set<String> fetchCurrentData = repository.findExistingNames(websiteList);

        websiteList.removeAll(fetchCurrentData); // this should get me the websites that are in csv but not in db

        Set<WebsiteInfo> websiteInfoSet = websiteList.stream()
                .map(WebsiteInfo::new).collect(Collectors.toSet());

        repository.saveAll(websiteInfoSet);

        return websiteList;
    }


    public ExtractionService(RestClient restClient, WebsiteInfoRepository repository) {
        this.restClient = restClient;
        this.repository = repository;
    }
}
