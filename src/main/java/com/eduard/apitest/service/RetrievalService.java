package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.eduard.apitest.util.Util.IGNORE_KEYWORDS;
import static com.eduard.apitest.util.Util.SOCIAL_DOMAINS;

@Service
public class RetrievalService {


    public Document retrieveInfo(String url){

        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        try {
            return Jsoup.connect(url)
                    .userAgent("Mozilla/5.0")
                    .timeout(10000)
                    .get();

        } catch (IOException e) {
            return null;
        }

    }


    public WebsiteInfo extractData(String url){

        Document landingPage = retrieveInfo(url);

        List<String> phoneList = extractPhoneList(landingPage); //try to get from landing page
        List<String> socialList = extractSocialList(landingPage);

        if(phoneList == null || phoneList.isEmpty()){
            //try contact page
            Document contactPage = retrieveInfo(url+"/contact");
            phoneList = extractPhoneList(contactPage);

            //if im already here and i have the contact page i can try the socials too
            if(socialList == null || socialList.isEmpty()){
                socialList = extractSocialList(contactPage);
            }
        }

        if(phoneList == null || phoneList.isEmpty()){
            //try contact page
            Document contactPage = retrieveInfo(url+"/contact-us");
            phoneList = extractPhoneList(contactPage);

            //if im already here and i have the contact page i can try the socials too
            if(socialList == null || socialList.isEmpty()){
                socialList = extractSocialList(contactPage);
            }
        }
        if(phoneList == null || phoneList.isEmpty()){
            //try contact page
            Document contactPage = retrieveInfo(url+"/contactus");
            phoneList = extractPhoneList(contactPage);

            //if im already here and i have the contact page i can try the socials too
            if(socialList == null || socialList.isEmpty()){
                socialList = extractSocialList(contactPage);
            }
        }

        //return directly and entity object since i got all the data
        return WebsiteInfo.builder()
                .websiteName(url)
                .phoneNumbers(phoneList)
                .socialMediaLinks(socialList)
                .build();

    }

    private List<String> extractPhoneList(Document page){

        Set<String> phoneList = new HashSet<>();

        String phoneRegex = "\\+?\\d{1,4}?[-.\\s]?\\(?\\d{1,3}?\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}";
        Pattern pattern = Pattern.compile(phoneRegex);
        Matcher matcher = pattern.matcher(page.text());



        while (matcher.find()){
            String phone = matcher.group().trim();
            if (phone.length() > 7){
                phoneList.add(phone);
            }
        }
        return phoneList.stream().toList();
    }

    private List<String> extractSocialList(Document page) {
        return page.select("a[href]") // 1. Select all links
                .stream()
                .map(element -> element.attr("abs:href").trim().toLowerCase()) // 2. Get absolute URL
                .filter(this::isSocial) // 3. Keep only social links
                .map(this::cleanUrl)    // 4. STRIP tracking parameters (the fix!)
                .filter(url -> !url.isEmpty())
                .distinct()
                .toList();  // 5. Use a Set to automatically remove duplicates
    }

    private String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return "";

        // Split by '?' to remove requestparams
        String base = url.split("\\?")[0];

        // Remove junk after last /
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }

        return base;
    }

    private boolean isSocial(String url) {
        if (url == null) return false;

        String lowerUrl = url.toLowerCase();

        boolean isTargetDomain = SOCIAL_DOMAINS.stream().anyMatch(domain ->
                lowerUrl.contains("://" + domain) ||
                        lowerUrl.contains("www." + domain)   // Strictier filter to fix the x problem
        );

        // ignore junk links
        boolean isNotJunk = IGNORE_KEYWORDS.stream().noneMatch(lowerUrl::contains);

        return isTargetDomain && isNotJunk;
    }
}
