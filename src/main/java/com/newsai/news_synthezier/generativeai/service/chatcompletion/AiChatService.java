package com.newsai.news_synthezier.generativeai.service.chatcompletion;

import com.newsai.news_synthezier.news.dto.Article;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.content.Media;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.multipart.MultipartFile;


import java.util.ArrayList;
import java.util.List;

@Service
public class AiChatService {

    private final ChatClient client;

    public AiChatService(ChatClient client){
        this.client = client;
    }


    public String chat(String message) {
        return client.prompt()
                .user(message)
                .call()
                .content();

    }

    public List<Article> extractSummarizedNews(MultipartFile multipartFile) {

        Resource resource = multipartFile.getResource();
        Media media = new Media(MimeTypeUtils.parseMimeType(multipartFile.getContentType()),resource);

        UserMessage userMessage = UserMessage.builder()
                .text("""
                 Sana bir gazete sayfasına ait görsel gönderiyorum.
                
                 Bu görselde birden fazla haber bulunabilir.
                 Her haberi, kendi haber küpürü (haber alanı) içinde değerlendir.
                
                 Aşağıdaki kurallara göre Article listesi üret:
                
                 1) Her gerçek haber için:
                    - Haberin başlığını çıkar.
                      * Başlık genellikle haber küpürü içinde
                        en büyük, en dikkat çekici yazıdır.
                      * Gazete adı, tarih, sayfa başlığı veya reklam metinlerini
                        başlık olarak kabul etme.
                    - Haberin içeriğini kısa ve öz şekilde özetle.
                
                 2) Şu tür içerikleri haber olarak alma:
                    - Reklamlar
                    - Kampanya / promosyon alanları
                    - Sayfa numarası, gazete logosu, tarih bilgileri
                
                  Sonuç olarak bir Article listesi döndür.
                """)
                .media(media)
                .build();

        return client.prompt()
                .messages(userMessage)
                .call()
                .entity(new ParameterizedTypeReference<List<Article>>() {});

    }

    public List<Article> extractSummarizedNews(MultipartFile[] multipartFiles) {

        List<Media> mediaList = new ArrayList<>();

        for (MultipartFile multipartFile : multipartFiles){
            Resource resource = multipartFile.getResource();
            Media media = new Media(MimeTypeUtils.parseMimeType(multipartFile.getContentType()),resource);
            mediaList.add(media);
        }

        UserMessage userMessage = UserMessage.builder()
                .text("""
                     Sana birden fazla gazete görseli gönderiyorum.
                     Her görsel farklı bir sayfaya veya farklı bir gazeteye ait olabilir.
                    
                     Önce her görseli kendi içinde analiz et,
                     ardından tüm görsellerdeki haberleri birlikte değerlendir.
                    
                     Aşağıdaki kurallara göre bir Article listesi üret:
                    
                     1) Her görsel için:
                        - Görselde yer alan tüm gerçek haberleri tespit et.
                        - Her haberi kendi haber küpürü içinde değerlendir.
                    
                     2) Her tespit edilen haber için:
                        - Haberin başlığını çıkar.
                        - İçeriğini kısa, net ve özet bir şekilde oluştur.
                    
                     3) Eğer aynı haber birden fazla görselde yer alıyorsa:
                        - Bu haberleri tek bir Article içinde birleştir.
                        - Farklı görsellerdeki içerikleri tek, tutarlı bir özet halinde topla.
                        - Gereksiz tekrarları kaldır.
                    
                     4) Aynı haber olup olmadığını anlamak için:
                        - Başlık benzerliği
                        - Temel olayın aynı olması
                                       - Konu, tarih veya yer bilgisinin örtüşmesi
                       gibi işaretleri kullan.
                
                    5) Aşağıdaki içerikleri haber olarak kabul etme:
                       - Gazete adı, tarih, sayfa başlığı
                       - Reklamlar veya promosyon alanları
                       - Künyeler, köşe başlıkları
                
                    Sonuç olarak, tüm görselleri kapsayan
                    tekrarsız bir Article listesi döndür.
                 """)
                .media(mediaList)
                .build();

        return client.prompt()
                .messages(userMessage)
                .call()
                .entity(new ParameterizedTypeReference<List<Article>>() {});



    }



}
