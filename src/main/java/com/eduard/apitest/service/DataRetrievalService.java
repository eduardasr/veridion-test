package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.eduard.apitest.util.Util.IGNORE_KEYWORDS;
import static com.eduard.apitest.util.Util.SOCIAL_DOMAINS;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataRetrievalService {


    /**
     * This method cleans the URL and gets the webpage
     * It returns a Document object containing the webpage text
     * It will be called more times to try different sublinks
     */
    public Document retrieveInfo(String url) {
        if (url == null || url.isBlank()) return null;

        String formattedUrl = url.toLowerCase().startsWith("http") ? url : "https://" + url;

        try {
            return Jsoup.connect(formattedUrl)
                    .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .timeout(15000)
                    .followRedirects(true)
                    .get();
        } catch (IOException e) {
            log.warn("Could not connect to {}: {}", formattedUrl, e.getMessage());
            return null;
        }
    }

    /**
     * This method extracts the data required
     * It will look for phone number and socials by different regex
     * Builds all into an entity
     */
    public WebsiteInfo extractData(String url) {
        Document landingPage = retrieveInfo(url);

        if (landingPage == null) {
            return new WebsiteInfo(url);
        }

        Set<String> allPhones = new HashSet<>(extractPhoneList(landingPage));
        Set<String> allSocials = new HashSet<>(extractSocialList(landingPage));

        if (allPhones.isEmpty() || allSocials.isEmpty()) {
            String contactUrl = findContactPageUrl(landingPage);
            if (contactUrl != null) {
                Document contactPage = retrieveInfo(contactUrl);
                if (contactPage != null) {
                    allPhones.addAll(extractPhoneList(contactPage));
                    allSocials.addAll(extractSocialList(contactPage));
                }
            }
        }

        return WebsiteInfo.builder()
                .websiteName(url)
                .phoneNumbers(allPhones.stream().toList())
                .socialMediaLinks(allSocials.stream().toList())
                .build();
    }


    /**
     * Gets the contact page by looking for the css link
     * A lot better than search blindly for /contact - /contact-us etc
     */
    private String findContactPageUrl(Document doc) {
        Element contactLink = doc.select("a[href*='contact']").first();
        return (contactLink != null) ? contactLink.attr("abs:href") : null;
    }

    /**
     * This method has 2 strategies
     * First looks for css tags while the Second one uses a regex to get the phone number
     */
    private List<String> extractPhoneList(Document page) {
        if (page == null) return List.of();

        Set<String> phones = new HashSet<>();

        Elements telLinks = page.select("a[href^='tel:']");
        for (Element link : telLinks) {
            String tel = link.attr("href").replace("tel:", "").trim();
            if (tel.length() > 7) phones.add(tel);
        }

        // Strategy 2 regex
        String phoneRegex = "\\+?\\d{1,4}?[-.\\s]?\\(?\\d{1,3}?\\)?[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,4}[-.\\s]?\\d{1,9}";
        Pattern pattern = Pattern.compile(phoneRegex);
        Matcher matcher = pattern.matcher(page.text());

        while (matcher.find()) {
            String phone = matcher.group().trim();
            if (phone.length() > 8 && phone.length() < 20) {
                phones.add(phone);
            }
        }
        return phones.stream().toList();
    }

    /**
     * This method gets the social media links by getting the css tags
     * It is easier since the social media has almost always a hyperlink
     * Some filters were added to keep only the hyperlinks that point to a social
     */
    private List<String> extractSocialList(Document page) {
        if (page == null) return List.of();

        return page.select("a[href]")
                .stream()
                .map(element -> element.attr("abs:href").trim().toLowerCase())
                .filter(this::isSocial)
                .map(this::cleanUrl)
                .filter(url -> !url.isEmpty())
                .distinct()
                .toList();
    }

    /**
     * This method cleans the url
     */
    private String cleanUrl(String url) {
        if (url == null || url.isEmpty()) return "";
        String base = url.split("\\?")[0];
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        return base;
    }

    /**
     * This method filters the links
     * Returns true if matches a social domain
     */
    private boolean isSocial(String url) {
        if (url == null || url.isBlank()) return false;
        String lowerUrl = url.toLowerCase();

        boolean isTargetDomain = SOCIAL_DOMAINS.stream().anyMatch(domain ->
                lowerUrl.contains("://" + domain) || lowerUrl.contains("www." + domain)
        );

        boolean isNotJunk = IGNORE_KEYWORDS.stream().noneMatch(lowerUrl::contains);
        return isTargetDomain && isNotJunk;
    }
}