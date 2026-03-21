package com.eduard.apitest.model;

import com.eduard.apitest.entity.WebsiteInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RetrievalDTO {

    String websiteName;
    List<String> phoneNumbers;
    List<String> socials;


    WebsiteInfo toEntity(RetrievalDTO dto){
       return WebsiteInfo.builder()
                .websiteName(dto.getWebsiteName())
                .phoneNumbers(dto.getPhoneNumbers())
                .socialMediaLinks(dto.getSocials())
                .build();
    }
}
