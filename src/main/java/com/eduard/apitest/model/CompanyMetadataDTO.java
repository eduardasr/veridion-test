package com.eduard.apitest.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CompanyMetadataDTO {
    private String domain;
    private String commercialName;
    private String legalName;
    private String allNames;
}