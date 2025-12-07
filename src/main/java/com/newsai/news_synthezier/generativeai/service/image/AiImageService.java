package com.newsai.news_synthezier.generativeai.service.image;


import org.springframework.ai.image.*;
import org.springframework.ai.openai.OpenAiImageModel;
import org.springframework.ai.openai.OpenAiImageOptions;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Service
public class AiImageService  {

    private final ImageModel imageModel;

    public AiImageService(ImageModel imageModel) {
        this.imageModel = imageModel;
    }

    public byte[] generate(String prompt) {
        ImageMessage imageMessage = new ImageMessage(prompt);
        ImageResponse imageResponse = imageModel.call(new ImagePrompt(
                imageMessage,
                OpenAiImageOptions.builder()
                        .quality("high")
                        .N(1)
                        .height(1024)
                        .width(1024)
                        .build()
        ));
        ImageGeneration imageGeneration = imageResponse.getResult();
        Image image = imageGeneration.getOutput();
        String base64 = image.getB64Json();

        return Base64.getDecoder().decode(base64);


    }


}
