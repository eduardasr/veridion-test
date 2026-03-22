package com.eduard.apitest.service;

import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchService {

    @Autowired
    private ElasticsearchOperations elasticsearchOperations;


    public List<WebsiteInfoSearch> elasticSearch(String userInput) {
        // Build a query that looks at the websiteName and socialLinks
        Query query = NativeQuery.builder()
                .withQuery(q -> q
                        .bool(b -> b
                                .should(s -> s
                                        .multiMatch(m -> m
                                                .fields("websiteName", "socialLinks")
                                                .query(userInput)
                                                .fuzziness("AUTO")
                                        )
                                )
                                .should(s -> s
                                        .multiMatch(m -> m
                                                .fields("websiteName", "socialLinks")
                                                .query(userInput)
                                                .type(TextQueryType.PhrasePrefix)
                                        )
                                )
                        )
                )
                .build();

        SearchHits<WebsiteInfoSearch> hits = elasticsearchOperations.search(query, WebsiteInfoSearch.class);

        return hits.stream()
                .map(SearchHit::getContent)
                .toList();
    }
}
