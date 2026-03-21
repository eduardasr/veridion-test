package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import com.eduard.apitest.repository.WebsiteInfoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class WebsiteInfoPersistenceService {

    private final WebsiteInfoRepository repository;
    @Value("${com.eduard.batch.size}")
    private String batchSize;

    @Transactional
    public void saveAllWebsites(List<WebsiteInfo> websiteList) {
        if (websiteList == null || websiteList.isEmpty()) {
            return;
        }


        int batchSize = 50;

        for (int i = 0; i < websiteList.size(); i += batchSize) {
            int end = Math.min(i + batchSize, websiteList.size());
            List<WebsiteInfo> batch = websiteList.subList(i, end);

            repository.saveAll(batch);
            // flush to force commit and gain performance
            repository.flush();
        }
    }

    public Set<String> findExistingNames(Set<String> websiteNames){
       return repository.findExistingNames(websiteNames);
    }

    public Page<WebsiteInfo> getAllRecords(Pageable pageable){
        return repository.findAll(pageable);
    }
    public List<String> getAllRecordsLight(){
        return repository.findAllWebsiteNames();

    }
    public void deleteAll(){
        repository.deleteAll();
    }
}
