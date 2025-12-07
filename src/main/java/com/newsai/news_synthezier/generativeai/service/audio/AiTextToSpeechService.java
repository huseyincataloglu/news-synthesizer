package com.newsai.news_synthezier.generativeai.service.audio;


import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.audio.tts.TextToSpeechPrompt;
import org.springframework.stereotype.Service;

@Service
public class AiTextToSpeechService {

    private final TextToSpeechModel textToSpeechModel;

    public AiTextToSpeechService(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }


    public byte[] narrate(String prompt) {
        TextToSpeechPrompt textToSpeechPrompt = new TextToSpeechPrompt(prompt);
        return textToSpeechModel.call(textToSpeechPrompt).getResult().getOutput();


    }

}
