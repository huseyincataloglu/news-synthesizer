package com.newsai.news_synthezier.restcontrolleradvice;

public class UrlValidationException extends RuntimeException {
    public UrlValidationException(String message) {
        super(message);
    }
}
