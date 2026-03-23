package com.eduard.apitest.service;

import com.eduard.apitest.entity.WebsiteInfo;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.doReturn;

class DataRetrievalServiceTest {

    private DataRetrievalService dataRetrievalService;

    @BeforeEach
    void setUp() {
        dataRetrievalService = Mockito.spy(new DataRetrievalService());
    }

    @Test
    void extractPhoneList_Success() {
        String html = "<html><body>" +
                "<a href='tel:+1234567890'>Call Us</a>" +
                "<p>Contact us at 0744 123 456</p>" +
                "</body></html>";
        Document doc = Jsoup.parse(html);

        doReturn(doc).when(dataRetrievalService).retrieveInfo("test.com");

        WebsiteInfo info = dataRetrievalService.extractData("test.com");

        assertTrue(info.getPhoneNumbers().contains("+1234567890"));
        assertTrue(info.getPhoneNumbers().stream().anyMatch(p -> p.contains("0744")));
    }

    @Test
    void extractSocialList_FiltersCorrectly() {
        String html = "<html><body>" +
                "<a href='https://www.facebook.com/mybusiness/'>FB</a>" +
                "<a href='https://twitter.com/mybusiness?ref=src'>Twitter</a>" +
                "<a href='https://google.com/search'>Search (Junk)</a>" +
                "</body></html>";

        Document doc = Jsoup.parse(html, "https://test.com");
        doReturn(doc).when(dataRetrievalService).retrieveInfo("test.com");

        WebsiteInfo info = dataRetrievalService.extractData("test.com");

        assertEquals(2, info.getSocialMediaLinks().size());
        assertTrue(info.getSocialMediaLinks().contains("https://www.facebook.com/mybusiness"));
        assertTrue(info.getSocialMediaLinks().contains("https://twitter.com/mybusiness"));
    }

    @Test
    void extractData_CrawlsContactPage() {

        String landingHtml = "<html><body><a href='/contact-us'>Contact</a></body></html>";
        String contactHtml = "<html><body><p>Call +44 7712 345678</p></body></html>";

        Document landingDoc = Jsoup.parse(landingHtml, "https://business.com");
        Document contactDoc = Jsoup.parse(contactHtml, "https://business.com/contact-us");

        doReturn(landingDoc).when(dataRetrievalService).retrieveInfo("business.com");
        doReturn(contactDoc).when(dataRetrievalService).retrieveInfo(argThat(s -> s.contains("contact-us")));
        WebsiteInfo info = dataRetrievalService.extractData("business.com");

        assertFalse(info.getPhoneNumbers().isEmpty());
        assertTrue(info.getPhoneNumbers().get(0).replace(" ","").contains("447712"));
    }

    @Test
    void retrieveInfo_FormatsUrl() {

        assertNull(dataRetrievalService.retrieveInfo(""));
        assertNull(dataRetrievalService.retrieveInfo(null));
    }
}