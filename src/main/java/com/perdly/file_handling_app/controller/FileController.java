package com.perdly.file_handling_app.controller;

import com.perdly.file_handling_app.service.FileService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.print.attribute.standard.Media;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@RestController
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService){
        this.fileService = fileService;
    }

    @PostMapping("/upload")
    public ResponseEntity<?> upload(@RequestParam("file")MultipartFile file){
        try {
            String savedName = fileService.upload(file);
            return ResponseEntity.ok(Map.of(
                    "message", "Upload success",
                    "filename", savedName
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }

    @GetMapping("/download/{filename}")
    public ResponseEntity<?> download(@PathVariable String filename){
        try {
            byte[] data = fileService.download(filename);

            Path path = Paths.get("uploads/" + filename);
            String mime = Files.probeContentType(path);
            if( mime == null) mime = "application/octet-stream";

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType(mime))
                    .body(data);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
               "error", e.getMessage()
            ));
        }
    }
}


