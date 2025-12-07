package com.newsai.news_synthezier.news.dto;



import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.URL;

public record UploadRequest(
        @NotBlank(message = "Url cannot be blank")
        @URL(message = "Invalid URL format")
        String url
) {


}
