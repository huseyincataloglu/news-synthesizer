package com.newsai.news_synthezier.news.service;


import com.newsai.news_synthezier.restcontrolleradvice.UploadVideoException;
import com.newsai.news_synthezier.restcontrolleradvice.UrlValidationException;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class UploadService {

    private static RestClient restClient = RestClient.create();

    public String uploadVideo(byte[] video,String url){

        ResponseEntity<Void> result = restClient.post()
                .uri(url)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(video)
                .retrieve()
                .toBodilessEntity();

        if(result.getStatusCode().is2xxSuccessful()){
            return "Upload is successfull: Url:" + url;
        }
        else {
            throw new UploadVideoException("Upload didnt succeed. Htt Response Status Code: " + result.getStatusCode());
        }


    }

    public void isUrlValid(String url){
        try{
            restClient.head().uri(url).retrieve().toBodilessEntity();
        }
        catch (RestClientException ex){
            throw new UrlValidationException("Url is invalid. Upload cannot be done\n The error message: " + ex.getMessage());
        }

    }



}
