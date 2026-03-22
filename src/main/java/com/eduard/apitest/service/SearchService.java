package com.eduard.apitest.service;

import co.elastic.clients.elasticsearch._types.query_dsl.TextQueryType;
import com.eduard.apitest.elasticSearch.WebsiteInfoSearch;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;


    /**
     * This method returns only one result
     * Has more params for the search but still uses the boost on the columns for returning the most important result
     */
    public Optional<WebsiteInfoSearch> findBestMatch(String name, String website, String phone, String facebook) {

        Query query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> {
                    if (StringUtils.hasText(website)) {
                        b.should(s -> s.match(m -> m.field("websiteName").query(website).boost(10f)));
                    }

                    if (StringUtils.hasText(name)) {
                        b.should(s -> s.multiMatch(mm -> mm
                                .fields("commercialName^3", "legalName^2", "allNames")
                                .query(name)
                                .fuzziness("AUTO")
                        ));
                    }

                    if (StringUtils.hasText(phone)) {
                        b.should(s -> s.match(m -> m.field("phoneNumbers").query(phone).boost(5f)));
                    }

                    if (StringUtils.hasText(facebook)) {
                        b.should(s -> s.match(m -> m.field("socialLinks").query(facebook).boost(3f)));
                    }

                    return b;
                }))
                .withMaxResults(1)
                .build();

        SearchHits<WebsiteInfoSearch> hits = elasticsearchOperations.search(query, WebsiteInfoSearch.class);

        return hits.stream()
                .map(SearchHit::getContent)
                .findFirst();
    }

    /**
     * This method is using elastic search to query the data from the input
     * It uses some of the most important methods from elastic search fuziness and boosting
     * It search the columns by importance
     * It has 2 different search methods one by fuzziness and one by prefix
     */
    public List<WebsiteInfoSearch> generalSearch(String userInput) {
        if (!StringUtils.hasText(userInput)) return List.of();

        Query query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .should(s -> s.multiMatch(m -> m
                                .fields("websiteName^4", "commercialName^3", "legalName^2")
                                .query(userInput)
                                .fuzziness("AUTO")
                        ))
                        .should(s -> s.multiMatch(m -> m
                                .fields("websiteName^4", "commercialName^3")
                                .query(userInput)
                                .type(TextQueryType.PhrasePrefix)
                        ))
                ))
                .build();

        return elasticsearchOperations.search(query, WebsiteInfoSearch.class)
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }
}