package com.newsai.news_synthezier.news.controller;


import com.newsai.news_synthezier.news.dto.UploadRequest;
import com.newsai.news_synthezier.news.service.NewsService;
import feign.FeignException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.util.Objects;

@RestController
public class NewsController {

    private final NewsService newsService;

    public NewsController(NewsService newsService) {
        this.newsService = newsService;
    }

    @PostMapping(
            value = "/news",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> synthesizeNews(
            @RequestPart MultipartFile[] multipartFile,
            @RequestPart(required = false) @Valid UploadRequest request
    ){
        if(request == null){
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .contentType(MediaType.valueOf("video/mp4"))
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"news.mp4\"")
                    .body(newsService.synthesizeNewsAndReturn(multipartFile));
        }
        else {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(newsService.synthesizeNewsAndUpload(multipartFile,request));
        }



    }


}
