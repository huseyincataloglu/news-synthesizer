package com.newsai.news_synthezier.news.service;


import com.newsai.news_synthezier.generativeai.service.audio.AiTextToSpeechService;
import com.newsai.news_synthezier.generativeai.service.image.AiImageService;
import com.newsai.news_synthezier.generativeai.service.chatcompletion.AiChatService;
import com.newsai.news_synthezier.news.domain.NewsItem;
import com.newsai.news_synthezier.news.dto.Article;
import com.newsai.news_synthezier.news.dto.UploadRequest;
import com.newsai.news_synthezier.util.VideoCreator;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;

@Service
public class NewsService implements NewsServiceInterface {

    private AiChatService chatService;
    private AiImageService imageService;
    private AiTextToSpeechService textToSpeechService;
    private UploadService uploadService;


    public NewsService(
            AiChatService chatService,
            AiImageService imageService,
            AiTextToSpeechService textToSpeechService,
            UploadService uploadService
            ) {
        this.chatService = chatService;
        this.imageService = imageService;
        this.textToSpeechService = textToSpeechService;
        this.uploadService = uploadService;
    }



    @Override
    public String synthesizeNewsAndUpload(MultipartFile[] files, UploadRequest uploadRequest) {
        uploadService.isUrlValid(uploadRequest.url());
        byte[] newsVideo = synthesizeNewsAndCreateVideo(files);
        return uploadService.uploadVideo(newsVideo,uploadRequest.url());

    }

    @Override
    public byte[] synthesizeNewsAndReturn(MultipartFile[] files) {
        return synthesizeNewsAndCreateVideo(files);
    }

    private byte[] synthesizeNewsAndCreateVideo(MultipartFile[] files){
        List<Article> articleList = extractNews(files);

        HashMap<String, NewsItem> newsItemHashMap = new HashMap<>();
        for (Article article : articleList){

            newsItemHashMap.putIfAbsent(
                    article.getTitle(),
                    new NewsItem.Builder().title(article.getTitle()).summary(article.getSummary()).build()
            );

            NewsItem newsItem = newsItemHashMap.get(article.getTitle());

            newsItem.setImageBytes(
                    generateNewsImage(newsItem.getSummary())
            );

            newsItem.setAudioBytes(
                    generateNewsAudio(
                            newsItem.getTitle(),newsItem.getSummary())
            );

            newsItem.setVideoBytes(generateVideo(newsItem.getAudioBytes(),newsItem.getImageBytes()));


        }
        List<NewsItem> newsItemList = newsItemHashMap.values().stream().toList();

        byte[] concatedVideo = VideoCreator.concatVideos(newsItemList.stream().map(
                newsItem -> newsItem.getVideoBytes()
        ).toList());
        return concatedVideo;

    }

    public List<Article> extractNews(MultipartFile[] files){
        if(files.length == 1){
            return chatService.extractSummarizedNews(files[0]);
        }
        return chatService.extractSummarizedNews(files);
    }


    public byte[] generateNewsImage(String summary){

        String topic = generateImageSafePrompt(summary);

        String prompt = """
                Create a generic, fictional illustration representing a news topic.
                
                Rules:
                - This is NOT a real event
                - This is NOT a real news story
                - Do not depict real people
                - Do not depict violence or distress
                - Use a neutral, symbolic, stock-photo style
                - The image should be an abstract or illustrative concept
                - Do NOT include text, headlines or logos
                
                Topic:
                {%s}
                """.formatted(topic);

        return imageService.generate(prompt);

    }

    public byte[] generateNewsAudio(String title,String summary){
        String prompt = """
                %s
                %s
                """.formatted(title,summary);

        return  textToSpeechService.narrate(prompt);

    }

    public byte[] generateVideo(byte[] audio,byte[] image){
        return VideoCreator.processVideo(audio,image);
    }


    private String generateImageSafePrompt(String summary){

        String prompt = """
                You will receive a news summary.
                
                Your task:
                Convert this summary into a SAFE, ABSTRACT, FICTIONAL visual concept
                that can be used for AI image generation.
                
                Rules:
                - Do NOT mention real events, real locations, or real people
                - Do NOT mention violence, injuries, death, or conflict
                - Do NOT describe distressing situations
                - Replace specific details with symbolic or abstract concepts
                - Use generic, illustrative language
                
                Output format:
                Return ONLY a single short descriptive sentence suitable for image generation.
                
                News summary:
                {%s}
                """.formatted(summary);
        return chatService.chat(prompt);
    }



}
