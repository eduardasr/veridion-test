package com.eduard.apitest.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataAnalysisDTO {

    private int totalRecords;
    private int recordsWithPhone;
    private int recordsWithSocial;
    private int recordsWithBoth;
    private int recordsWithoutAnyScrapedData;
    private int recordsWithCompanyNames;

    /**
     * Returns the coverage %
     */
    public double getScrapeCoveragePercentage() {
        if (totalRecords == 0) return 0.0;
        return ((double) (totalRecords - recordsWithoutAnyScrapedData) / totalRecords) * 100;
    }
}