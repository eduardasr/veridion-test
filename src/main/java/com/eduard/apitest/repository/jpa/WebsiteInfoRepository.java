package com.eduard.apitest.repository.jpa;

import com.eduard.apitest.entity.WebsiteInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface WebsiteInfoRepository extends JpaRepository<WebsiteInfo, String> {



    Optional<WebsiteInfo> findByWebsiteName(String websiteName);

    @Query("SELECT w.websiteName FROM WebsiteInfo w WHERE w.websiteName IN :names")
    Set<String> findExistingNames(@Param("names") Collection<String> names);

    @Query("SELECT w.websiteName FROM WebsiteInfo w")
    List<String> findAllWebsiteNames();

    @Query("SELECT w FROM WebsiteInfo w WHERE w.companyCommercialName IS NULL")
    List<WebsiteInfo> findRecordsMissingMetadata();

    @Query("SELECT w.websiteName, w.phoneNumbers, w.socialMediaLinks FROM WebsiteInfo w WHERE w.websiteName IN :names")
    List<WebsiteInfo> findRecordsByNames(@Param("names") Collection<String> names);

}