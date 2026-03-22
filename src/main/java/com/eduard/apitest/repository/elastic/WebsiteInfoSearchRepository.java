package com.eduard.apitest.repository.elastic;

import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WebsiteInfoSearchRepository extends ElasticsearchRepository<WebsiteInfoSearch, Long> {

    List<WebsiteInfoSearch> findByWebsiteNameContaining(String name);
    List<WebsiteInfoSearch> findByWebsiteName(String websiteName);

}
