package com.eduard.apitest.elasticSearch;


import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.util.List;


@Document(indexName = "websites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteInfoSearch {

    @Id
    private Long id;

    @Field(type = FieldType.Text, analyzer = "standard")
    private String websiteName;

    @Field(type = FieldType.Text)
    private List<String> socialLinks;

    @Field(type = FieldType.Keyword)
    private List<String> phoneNumbers;
}
