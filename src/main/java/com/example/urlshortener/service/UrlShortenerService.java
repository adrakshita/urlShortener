package com.example.urlshortener.service;

import com.example.urlshortener.dto.ShortenRequest;
import com.example.urlshortener.dto.ShortenResponse;

public interface UrlShortenerService {
    ShortenResponse shorten(ShortenRequest request);
    String resolveOriginalUrl(String shortCode);
}
