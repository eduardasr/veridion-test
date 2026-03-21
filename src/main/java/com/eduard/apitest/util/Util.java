package com.eduard.apitest.util;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Util {

    public static String downloadUrlTemplate = "https://drive.google.com/uc?export=download&id=";

    public static final List<String> SOCIAL_DOMAINS = List.of(
            "facebook.com", "instagram.com", "twitter.com",
            "x.com", "linkedin.com", "youtube.com", "tiktok.com"
    );

    public static final List<String> IGNORE_KEYWORDS = List.of(
            "/sharer", "/share", "/intent", "plugins/", "privacy", "terms", "google.com/maps"
    );

    public static String extractId(String url) {

        Pattern pattern = Pattern.compile("/d/([a-zA-Z0-9_-]+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Invalid Google Drive Link!");
    }

}
