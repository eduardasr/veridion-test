package com.eduard.apitest.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DataAnalysisDTO {
    private int totalRecords;
    private int bothPhoneAndSocial;
    private int onlyPhones;
    private int onlySocials;
    private int neither;
}