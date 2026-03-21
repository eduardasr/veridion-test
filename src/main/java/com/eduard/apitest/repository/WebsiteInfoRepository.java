package com.eduard.apitest.repository;

import com.eduard.apitest.entity.WebsiteInfo;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Repository
public interface WebsiteInfoRepository extends JpaRepository<WebsiteInfo, Long> {


    List<WebsiteInfo> findWebsiteInfoByWebsiteName(String websiteName);

    @Query("SELECT w.websiteName FROM WebsiteInfo w WHERE w.websiteName IN :names")
    Set<String> findExistingNames(@Param("names") Collection<String> names);

    @Query("SELECT w.websiteName FROM WebsiteInfo w")
    List<String> findAllWebsiteNames();
    //@Query("SELECT w.websiteName FROM WebsiteInfo w")
    //List<String> findAllWebsiteNames(Pageable pageable);
}
