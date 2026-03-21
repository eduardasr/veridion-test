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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true, nullable = false)
    private String websiteName;

    // Stores phone numbers in a separate joined table automatically
    @ElementCollection
    @CollectionTable(name = "website_phones", joinColumns = @JoinColumn(name = "website_id"))
    @Column(name = "phone_number")
    private List<String> phoneNumbers;

    // Stores social media links in a separate joined table automatically
    @ElementCollection
    @CollectionTable(name = "website_socials", joinColumns = @JoinColumn(name = "website_id"))
    @Column(name = "social_link", length = 1000)
    private List<String> socialMediaLinks;


    public WebsiteInfo(String websiteName) {
        this.websiteName = websiteName;
    }
}
