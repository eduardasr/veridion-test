package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import org.jsoup.HttpStatusException;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

        List<String> phoneList = new ArrayList<>();

        String phoneRegex = "\\+?\\d{1,4}?[-.\\s]?\\(?\\d{1,3}?\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}";
        Pattern pattern = Pattern.compile(phoneRegex);
        Matcher matcher = pattern.matcher(page.text());



        while (matcher.find()){
            String phone = matcher.group().trim();
            if (phone.length() > 7){
                phoneList.add(phone);
            }
        }
        return phoneList;
    }

    private List<String> extractSocialList(Document page){

        List<String> socialList = new ArrayList<>();

        Elements links = page.select("a[href]");

        for (Element element : links){
            String url = element.attr("abs:href").toLowerCase().trim();

            if(isSocial(url)) socialList.add(url);
        }
    return socialList;
    }

    private boolean isSocial(String url) {
        return url.contains("facebook.com") ||
                url.contains("instagram.com") ||
                url.contains("twitter.com") ||
                url.contains("x.com") ||
                url.contains("linkedin.com") ||
                url.contains("youtube.com") ||
                url.contains("tiktok.com");
    }
}
