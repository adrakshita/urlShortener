package com.example.urlshortener.dto;

import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record ShortenRequest(
    @NotBlank(message = "originalUrl must not be blank")
    @URL(message = "originalUrl must be a valid URL")
    String originalUrl
) {}
