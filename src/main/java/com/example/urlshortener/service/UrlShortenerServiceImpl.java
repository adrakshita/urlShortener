package com.example.urlshortener.service;

import com.example.urlshortener.dto.ShortenRequest;
import com.example.urlshortener.dto.ShortenResponse;
import com.example.urlshortener.exception.CodeGenerationException;
import com.example.urlshortener.exception.ShortCodeNotFoundException;
import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;

@Service
public class UrlShortenerServiceImpl implements UrlShortenerService {

    private static final String ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final int CODE_LENGTH = 6;
    private static final int MAX_RETRIES = 5;

    private final UrlRepository urlRepository;
    private final SecureRandom random = new SecureRandom();

    @Value("${app.base-url}")
    private String baseUrl;

    public UrlShortenerServiceImpl(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    @Override
    public ShortenResponse shorten(ShortenRequest request) {
        String shortCode = generateUniqueCode();
        Instant now = Instant.now();
        urlRepository.save(new UrlMapping(shortCode, request.originalUrl(), now));
        return new ShortenResponse(shortCode, baseUrl + "/" + shortCode, request.originalUrl(), now);
    }

    @Override
    public String resolveOriginalUrl(String shortCode) {
        return urlRepository.findById(shortCode)
                .map(UrlMapping::getOriginalUrl)
                .orElseThrow(() -> new ShortCodeNotFoundException(shortCode));
    }

    private String generateUniqueCode() {
        for (int i = 0; i < MAX_RETRIES; i++) {
            String code = randomCode();
            if (!urlRepository.existsById(code)) {
                return code;
            }
        }
        throw new CodeGenerationException("Failed to generate a unique short code after " + MAX_RETRIES + " attempts");
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
