package com.perdly.file_handling_app.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileService {
    @Value("${app.upload.dir}")
    private String uploadDir;

    @PostConstruct
    public void init() throws IOException {
        Path path = Paths.get(uploadDir);
        if (!Files.exists(path)) Files.createDirectories(path);
    }

    public String upload(MultipartFile file) throws IOException {
        // cek apakah file kosong
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empthy");
        }

        // cek path transferal
        String originalName = file.getOriginalFilename();
        if (originalName.contains("../")){
            throw new IllegalArgumentException("File name contains path transferal issue");
        }

        // cek valid file
        if(!originalName.matches(".*\\.(jpg|jpeg|png)$")){
            throw new RuntimeException("File harus berformat JPG atau PNG");
        }

        // generate file dengan nama unik
        String ext = originalName.substring(originalName.lastIndexOf("."));
        String newName = UUID.randomUUID().toString() + ext;

        // set target simpan file
        Path target = Paths.get(uploadDir).resolve(newName);

        // Buffered copy
        try (
                BufferedInputStream bis = new BufferedInputStream(file.getInputStream());
                BufferedOutputStream bos = new BufferedOutputStream(Files.newOutputStream(target))
        ){
            bis.transferTo(bos);
        }
        return newName;
    }

    public byte[] download(String fileName) throws IOException {
        if(fileName.contains("..")){
            throw new IllegalArgumentException("Invalid file path");
        }

        Path filePath = Paths.get(uploadDir).resolve(fileName);

        if(!Files.exists(filePath)){
            throw new FileNotFoundException("File not found");
        }

        return Files.readAllBytes(filePath);
    }
}
