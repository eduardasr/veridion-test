package com.eduard.apitest.service;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.repository.jpa.WebsiteInfoRepository;
import com.eduard.apitest.repository.elastic.WebsiteInfoSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class WebsiteInfoPersistenceService {

    private final WebsiteInfoRepository repository;
    private final WebsiteInfoSearchRepository elasticRepository;

    @Value("${com.eduard.batch.size:50}")
    private int configBatchSize;

    public void saveAllWebsites(List<WebsiteInfo> websiteList) {
        if (websiteList == null || websiteList.isEmpty()) return;

        for (int i = 0; i < websiteList.size(); i += configBatchSize) {
            int end = Math.min(i + configBatchSize, websiteList.size());
            List<WebsiteInfo> batch = websiteList.subList(i, end);

            saveBatch(batch);
        }
    }

    @Transactional
    public void saveBatch(List<WebsiteInfo> batch) {

        List<WebsiteInfo> savedData = repository.saveAll(batch);

        List<WebsiteInfoSearch> elasticData = savedData.stream()
                .map(this::mapToSearchDoc)
                .toList();

       elasticRepository.saveAll(elasticData);

    }

    private WebsiteInfoSearch mapToSearchDoc(WebsiteInfo info) {
        return WebsiteInfoSearch.builder()
                .id(info.getId())
                .websiteName(info.getWebsiteName())
                .socialLinks(info.getSocialMediaLinks())
                .phoneNumbers(info.getPhoneNumbers())
                .build();
    }


    public Set<String> findExistingNames(Set<String> websiteNames){
       return repository.findExistingNames(websiteNames);
    }
    @ReadOnlyProperty
    public Page<WebsiteInfo> getAllRecords(Pageable pageable){
        return repository.findAll(pageable);
    }
    @ReadOnlyProperty
    public List<String> getAllRecordsLight(){
        return repository.findAllWebsiteNames();

    }
    public void deleteAll(){
        repository.deleteAll();
    }
}
