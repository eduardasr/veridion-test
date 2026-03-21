package com.eduard.apitest.model;

import com.eduard.apitest.entity.WebsiteInfo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteInfoDTO {

    String websiteName;
    List<String> phoneNumbers;
    List<String> socials;


    WebsiteInfo toEntity(WebsiteInfoDTO dto){
       return WebsiteInfo.builder()
                .websiteName(dto.getWebsiteName())
                .phoneNumbers(dto.getPhoneNumbers())
                .socialMediaLinks(dto.getSocials())
                .build();
    }
}
