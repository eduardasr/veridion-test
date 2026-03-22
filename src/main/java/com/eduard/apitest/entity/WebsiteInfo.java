package com.eduard.apitest.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Table(name = "website_info")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebsiteInfo {

    @Id
    @Column(name = "website_name", nullable = false)
    private String websiteName;

    @ElementCollection
    @CollectionTable(name = "website_phones", joinColumns = @JoinColumn(name = "website_name"))
    @Column(name = "phone_number")
    private List<String> phoneNumbers;

    @ElementCollection
    @CollectionTable(name = "website_socials", joinColumns = @JoinColumn(name = "website_name"))
    @Column(name = "social_link", length = 1000)
    private List<String> socialMediaLinks;

    @Column(name = "commercial_name")
    private String companyCommercialName;

    @Column(name = "legal_name")
    private String companyLegalName;

    @Column(name = "all_names", columnDefinition = "TEXT")
    private String companyAllAvailableNames;

    public WebsiteInfo(String websiteName) {
        this.websiteName = websiteName;
    }
}