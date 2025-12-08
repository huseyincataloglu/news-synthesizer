package com.newsai.news_synthezier.util;

import com.newsai.news_synthezier.news.domain.NewsItem;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


public class VideoCreator {

    public static byte[] processVideo(byte[] audioByte, byte[] imageByte) {
        try {
            File tempImage = File.createTempFile("news_image", ".png");
            File tempAudio = File.createTempFile("news_audio", ".mp3");
            File tempVideo = File.createTempFile("news_video", ".mp4");

            Files.write(tempImage.toPath(), imageByte);
            Files.write(tempAudio.toPath(), audioByte);

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-y",
                    "-loop", "1",
                    "-i", tempImage.getAbsolutePath(),
                    "-i", tempAudio.getAbsolutePath(),
                    "-c:v", "libx264",
                    "-tune", "stillimage",
                    "-c:a", "aac",
                    "-b:a", "192k",
                    "-pix_fmt", "yuv420p",
                    "-shortest",
                    tempVideo.getAbsolutePath()
            );

            pb.redirectErrorStream(true); // stderr + stdout birleşir
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[FFMPEG] " + line);
                }
            }

            int exitCode = process.waitFor();
            System.out.println("FFmpeg finished with code: " + exitCode);

            byte[] videoBytes = Files.readAllBytes(tempVideo.toPath());

            tempImage.delete();
            tempAudio.delete();
            tempVideo.delete();

            return videoBytes;

        } catch (Exception ex) {
            ex.printStackTrace();
            throw new RuntimeException("Video creation failed", ex);
        }
    }




    public static byte[] concatVideos(List<byte[]> videoList) {
        try {
            List<File> tempVideoFiles = new ArrayList<>();

            for (byte[] video : videoList) {
                File tempVideo = File.createTempFile("news_video_", ".mp4");
                Files.write(tempVideo.toPath(), video);
                tempVideoFiles.add(tempVideo);
            }

            File listFile = File.createTempFile("ffmpeg_concat_", ".txt");


            try (BufferedWriter bw = new BufferedWriter(new FileWriter(listFile))) {
                for (File video : tempVideoFiles) {
                    bw.write("file '" + video.getAbsolutePath().replace("\\", "/") + "'");
                    bw.newLine();
                }
            }

            File output = File.createTempFile("final_news_", ".mp4");

            ProcessBuilder pb = new ProcessBuilder(
                    "ffmpeg",
                    "-y",
                    "-f", "concat",
                    "-safe", "0",
                    "-i", listFile.getAbsolutePath(),
                    "-c", "copy",
                    output.getAbsolutePath()
            );


            pb.redirectErrorStream(true);
            Process process = pb.start();

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[FFMPEG-CONCAT] " + line);
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                throw new RuntimeException("FFmpeg concat failed with code " + exitCode);
            }

            byte[] result = Files.readAllBytes(output.toPath());


            for (File f : tempVideoFiles) f.delete();
            listFile.delete();
            output.delete();

            return result;

        } catch (Exception ex) {
            throw new RuntimeException("Video concatenation failed", ex);
        }
    }






}
