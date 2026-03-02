package com.example.demo.utils;

public class AiUtils {
    public static String cleanJson(String rawText) {
        if (rawText == null) return "{}";
        int start = rawText.indexOf("{");
        int end = rawText.lastIndexOf("}");
        if (start == -1 || end == -1 || start >= end) {
            return "{}";
        }
        return rawText.substring(start, end + 1);
    }
}