package com.newsai.news_synthezier.news.domain;

import lombok.Data;

@Data
public class NewsItem {

    private String title;
    private String summary;

    private byte[] imageBytes;
    private byte[] audioBytes;
    private byte[] videoBytes;


    public static class Builder{

        private NewsItem newsItem;

        public Builder(){
            this.newsItem = new NewsItem();
        }


        public Builder title(String title){
            newsItem.setTitle(title);
            return this;
        }
        public Builder summary(String summary){
            newsItem.setSummary(summary);
            return this;
        }
        public Builder image(byte[] imageBytes){
            newsItem.setImageBytes(imageBytes);
            return this;
        }
        public Builder audio(byte[] audioBytes){
            newsItem.setAudioBytes(audioBytes);
            return this;
        }
        public Builder video(byte[] videoBytes){
            newsItem.setVideoBytes(videoBytes);
            return this;
        }
        public NewsItem build(){
            return this.newsItem;
        }


    }

}
