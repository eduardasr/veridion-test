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


    @Transactional
    public void saveBatch(List<WebsiteInfo> batch) {

        List<WebsiteInfo> savedData = repository.saveAll(batch);

        List<WebsiteInfoSearch> elasticData = savedData.stream()
                .map(this::mapToSearchDoc)
                .toList();

        try {
            elasticRepository.saveAll(elasticData);
        }catch (Exception e){ // runtimeException should trigger a rollback
            throw new RuntimeException("Elastic save failed, will rollback DB data");
        }
        log.debug("Saving data");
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
