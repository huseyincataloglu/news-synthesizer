package com.newsai.news_synthezier.news.service;


import com.newsai.news_synthezier.news.dto.UploadRequest;
import org.springframework.web.multipart.MultipartFile;

public interface NewsServiceInterface {

    String synthesizeNewsAndUpload(MultipartFile[] files,UploadRequest uploadRequest);
    byte[] synthesizeNewsAndReturn(MultipartFile[] files);



}
