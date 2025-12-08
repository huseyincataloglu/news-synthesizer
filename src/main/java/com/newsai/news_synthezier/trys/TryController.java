package com.newsai.news_synthezier.trys;

import com.newsai.news_synthezier.generativeai.service.audio.AiTextToSpeechService;
import com.newsai.news_synthezier.generativeai.service.chatcompletion.AiChatService;
import com.newsai.news_synthezier.generativeai.service.image.AiImageService;
import com.newsai.news_synthezier.news.dto.Article;
import com.newsai.news_synthezier.news.service.NewsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import java.util.List;

// Sandbox controller for inspecting AI models
@RestController
@RequestMapping("/sandbox")
public class TryController {
    private final Logger logger = LoggerFactory.getLogger(TryController.class);

    private NewsService newsService;

    public TryController(
            AiChatService aiChatService,AiImageService aiImageService,
            AiTextToSpeechService aiTextToSpeechService,
            NewsService newsService
    ) {

        this.newsService = newsService;
    }

    @PostMapping(value = "/files",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<Article>> getArticle(
            @RequestPart MultipartFile[] files
    ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(newsService.extractNews(files));


    }

    @PostMapping(value = "/images",consumes = MediaType.APPLICATION_JSON_VALUE,produces = MediaType.IMAGE_PNG_VALUE)
    public ResponseEntity<?> getImage(
            @RequestBody TryImageRequest imageRequest
            ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .contentType(MediaType.IMAGE_PNG)
                .body(newsService.generateNewsImage(imageRequest.summary()));


    }

    //This endpoint provides downloading the audio file
    @PostMapping(value = "/audios",consumes = MediaType.APPLICATION_JSON_VALUE,produces = "audio/mpeg")
    public ResponseEntity<?> getAudio(
            @RequestBody TryAudioFields audioFields
    ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .contentType(MediaType.valueOf("audio/mpeg"))
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"news.mp3\""
                )
                .body(newsService.generateNewsAudio(audioFields.title(),audioFields.summary()));

    }

    @PostMapping(value = "/videos",consumes = MediaType.MULTIPART_FORM_DATA_VALUE,produces = "video/mp4")
    public ResponseEntity<?> getVideo(
        @RequestPart MultipartFile audio,
        @RequestPart MultipartFile image
    ) throws IOException {
        return ResponseEntity.status(HttpStatus.OK)
                .contentType(MediaType.valueOf("video/mp4"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"news.mp4\"")
                .body(newsService.generateVideo(audio.getBytes(),image.getBytes()));

    }


    //Full pipeline = extracting news + audio creation + image creation + video creation
    // For a image or images
    @PostMapping(value = "/concatVideos",consumes = MediaType.MULTIPART_FORM_DATA_VALUE,produces = "video/mp4")
    public ResponseEntity<?> getVideosFromFile(
            @RequestPart MultipartFile[] multipartFile
    ){
        return ResponseEntity
                .status(HttpStatus.OK)
                .contentType(MediaType.valueOf("video/mp4"))
                .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\"news_video.mp4\"")
                .body(newsService.synthesizeNewsAndReturn(multipartFile));


    }



}
