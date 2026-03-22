package com.eduard.apitest.service;


import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.model.WebsiteInfoDTO;
import com.eduard.apitest.util.Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.eduard.apitest.util.Util.downloadUrlTemplate;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExtractionService {

    private final RestClient restClient;
    private final WebsiteInfoPersistenceService persistenceService;
    private final DataRetrievalService dataRetrievalService;
    private final Executor executorService = Executors.newFixedThreadPool(20);


    @Value("${com.eduard.update.url}")
    private String downloadUrl;
    @Value("${com.eduard.batch.size:50}")
    private int configBatchSize;

    //this will update the list in a DB
    public List<WebsiteInfoDTO> updateWebsiteList(){

        String fileId = Util.extractId(downloadUrl); // get only the fileid from the full url
        String cleanedDownloadUrl = downloadUrlTemplate + fileId;  // transform it in a download url

        log.debug("Download URL:");
        log.debug(cleanedDownloadUrl);

        // callout to the url to download the file
        Resource resource = restClient.get()
                .uri(cleanedDownloadUrl)
                .retrieve()
                .body(Resource.class);

        if(resource == null || !resource.exists()){
            log.error("Resource doesn`t exist, no file was downloaded");
            return null;
        }

        Set<String> websiteList= getWebsitesListFromCSV(resource); //basic stream

        List<WebsiteInfo> savedWebsites = checkForDuplicatesAndSave(websiteList);

        //transform the list into a DTO
        return savedWebsites.stream()
                .map(websiteInfo -> WebsiteInfoDTO.builder()
                        .websiteName(websiteInfo.getWebsiteName())
                        .phoneNumbers(websiteInfo.getPhoneNumbers())
                        .socials(websiteInfo.getSocialMediaLinks())
                        .build()).toList();

    }


    Set<String> getWebsitesListFromCSV (Resource resource){
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream())
        )) {
            return reader.lines()
                    .skip(1) // skip the header
                    .map(line -> {
                        String[] fields = line.split(","); // this is in case another column is added to the csv
                        return fields[0].trim();
                    })
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());

        } catch (Exception e) {
            throw new RuntimeException("Failed to parse CSV file", e);
        }
    }


    List<WebsiteInfo> checkForDuplicatesAndSave(Set<String> websiteList){

        // get from db all the records that are in csv
        Set<String> fetchCurrentData = persistenceService.findExistingNames(websiteList);

        log.debug("From the " + websiteList.size() + " records that i found in the CSV");
        log.debug("I found " + fetchCurrentData.size() + " records already saved");

        websiteList.removeAll(fetchCurrentData); // this should get me the websites that are in csv but not in db

        log.debug("I just have to save " + websiteList.size() + " records");

        if(websiteList.isEmpty()) return new ArrayList<>(); // just return an empty list to skip everything else

        //save all new data
        List<WebsiteInfo> websiteInfoList = getAllDataAndSave(websiteList);

        return websiteInfoList;
    }

    List<WebsiteInfo> getAllDataAndSave(Set<String> websiteslist){

        //completable future with an executorservice for multithreading
        List<CompletableFuture<WebsiteInfo>> futureList = websiteslist.stream()
                .map(url -> CompletableFuture.supplyAsync(() -> dataRetrievalService.extractData(url), executorService)
                        .orTimeout(30, TimeUnit.SECONDS) // Don't let one slow site hang your app
                        .exceptionally(ex -> {
                            log.error("Error scraping {}: {}", url, ex.getMessage());
                            return new WebsiteInfo(url); // Return skeleton on failure
                        }))
                .toList();

        //allof to wait for the stream above to finish
        CompletableFuture.allOf(futureList.toArray(new CompletableFuture[0])).join();

        List<WebsiteInfo> fullwebsitedata = futureList.stream()
                .map(CompletableFuture::join)
                .toList();


            //save the data in chunk with a custom persistence service
        for (int i = 0; i < fullwebsitedata.size(); i += configBatchSize) {
            int end = Math.min(i + configBatchSize, fullwebsitedata.size());
            List<WebsiteInfo> batch = fullwebsitedata.subList(i, end);

            persistenceService.saveBatch(fullwebsitedata);
        }

        return fullwebsitedata;
    }

}
