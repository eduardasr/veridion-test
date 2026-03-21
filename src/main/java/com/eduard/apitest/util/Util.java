package com.eduard.apitest.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Util {

    public static String downloadUrlTemplate = "https://drive.google.com/uc?export=download&id=";

    public static String extractId(String url) {
        // Regex to find the ID between '/d/' and the next '/'
        Pattern pattern = Pattern.compile("/d/([a-zA-Z0-9_-]+)");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new IllegalArgumentException("Invalid Google Drive Link!");
    }

}
