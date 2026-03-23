package com.eduard.apitest.repository.elastic;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WebsiteInfoSearchRepository extends ElasticsearchRepository<WebsiteInfoSearch, String> {


    Optional<WebsiteInfoSearch> findByWebsiteName(String websiteName);

    List<WebsiteInfoSearch> findByCommercialName(String commercialName);

    List<WebsiteInfoSearch> findByPhoneNumbersContaining(String phoneNumber);
}