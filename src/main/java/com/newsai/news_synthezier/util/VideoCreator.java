package com.newsai.news_synthezier.util;

import com.newsai.news_synthezier.news.domain.NewsItem;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class VideoCreator {

    public static byte[] processVideo(byte[] audioByte, byte[] imageByte){
        try {
            File tempImage = File.createTempFile("news_image",".png");
            File tempAudio = File.createTempFile("news_audio",".mp3");
            File tempVideo = File.createTempFile("news_video", ".mp4");

            Files.write(tempImage.toPath(),imageByte);
            Files.write(tempAudio.toPath(),audioByte);

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-y",
                    "-loop", "1",
                    "-i", tempImage.toString(),
                    "-i", tempAudio.toString(),
                    "-c:v", "libx264",
                    "-tune", "stillimage",
                    "-c:a", "aac",
                    "-b:a", "192k",
                    "-pix_fmt", "yuv420p",
                    "-shortest",
                    tempVideo.getAbsolutePath()
            );

            pb.redirectErrorStream(true);

            Process process = pb.start();

            try (BufferedReader reader =
                         new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }
            }
            //Waits for the end of the video creation process
            // blocks the current thread
            process.waitFor();
            // 3) Video dosyasını oku
            byte[] videoBytes = Files.readAllBytes(tempVideo.toPath());

            // 4) Temp dosyaları sil
            tempImage.delete();
            tempAudio.delete();
            tempVideo.delete();

            return videoBytes;

        }
        catch (Exception ex){
            throw new RuntimeException("Video creation failed");
        }

    }



    public static byte[] concatVideos(List<byte[]> videoList){
        try {
            List<File> tempVideoFiles = new ArrayList<>();
            for(byte[] video : videoList){
                File tempVideoFile = File.createTempFile("news_video",".mp4");
                Files.write(tempVideoFile.toPath(),video);
                tempVideoFiles.add(tempVideoFile);
            }
            File listFile = File.createTempFile("ffmpeg_concat_", ".txt");

            BufferedWriter bw = new BufferedWriter(new FileWriter(listFile));
            for (File video : tempVideoFiles) {
                bw.write("file '" + video.getAbsolutePath().replace("\\", "/") + "'");
                bw.newLine();
            }


            File output = new File("final_news_video.mp4");

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg", "-y",
                    "-f", "concat",
                    "-safe", "0",
                    "-i", listFile.getAbsolutePath(),
                    "-c", "copy",
                    output.getAbsolutePath()
            );

            pb.inheritIO();
            Process p = pb.start();
            p.waitFor();

            return Files.readAllBytes(output.toPath());
        }
        catch (Exception ex){
            throw new RuntimeException("Video concatenation failed");
        }


    }






}
