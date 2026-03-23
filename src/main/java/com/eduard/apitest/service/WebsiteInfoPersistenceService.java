package com.eduard.apitest.service;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.repository.elastic.WebsiteInfoSearchRepository;
import com.eduard.apitest.repository.jpa.WebsiteInfoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Set;


/**
 * This class is to make sure that every save is sync between DB and elastic
 * It purpose is to be a proxy between other services and repositories
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class WebsiteInfoPersistenceService {

    private final WebsiteInfoRepository jpaRepository;
    private final WebsiteInfoSearchRepository searchRepository;


    public Set<String> findExistingNames(Collection<String> names) {
        return jpaRepository.findExistingNames(names);
    }

    public List<String> findAllWebsiteNames() {
        return jpaRepository.findAllWebsiteNames();
    }

    public Page<WebsiteInfo> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable);
    }

    /**
     * This method is transactional and handles a chunk save
     * still not 100% safe since transactional is effective only in relational DB
     * might cause desync with elasticsearch
     */
    @Transactional
    public void saveBatch(List<WebsiteInfo> websiteInfoList) {
        if (websiteInfoList.isEmpty()) return; 

        log.info("Saving batch of {} records to SQL and Elasticsearch", websiteInfoList.size());

        List<WebsiteInfo> savedEntities = jpaRepository.saveAll(websiteInfoList);

        List<WebsiteInfoSearch> searchModels = savedEntities.stream()
                .map(this::mapToSearchModel)
                .toList();

        searchRepository.saveAll(searchModels);

        log.debug("Successfully synchronized {} records to Elasticsearch", searchModels.size());
    }

    @Transactional
    public void save(WebsiteInfo websiteInfo) {
        WebsiteInfo saved = jpaRepository.save(websiteInfo);
        searchRepository.save(mapToSearchModel(saved));
    }

    @Transactional
    public void deleteAll() {
        log.warn("Deleting all data from SQL and Elasticsearch indexes.");
        jpaRepository.deleteAll();
        searchRepository.deleteAll();
    }

    private WebsiteInfoSearch mapToSearchModel(WebsiteInfo entity) {
        return WebsiteInfoSearch.builder()
                .websiteName(entity.getWebsiteName())
                .commercialName(entity.getCompanyCommercialName())
                .legalName(entity.getCompanyLegalName())
                .allNames(entity.getCompanyAllAvailableNames())
                .phoneNumbers(entity.getPhoneNumbers())
                .socialLinks(entity.getSocialMediaLinks())
                .build();
    }
}