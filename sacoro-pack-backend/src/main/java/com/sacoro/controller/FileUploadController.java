package com.sacoro.controller;

import com.sacoro.entity.PhotoAttachment;
import com.sacoro.repository.PhotoAttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final PhotoAttachmentRepository repository;

    @PostMapping("/upload")
    public String upload(
            @RequestParam MultipartFile file,
            @RequestParam String refType,
            @RequestParam Long refId) throws Exception {

        Path path = Paths.get("uploads/" + file.getOriginalFilename());
        Files.createDirectories(path.getParent());
        Files.write(path, file.getBytes());

        repository.save(
                PhotoAttachment.builder()
                        .fileName(file.getOriginalFilename())
                        .filePath(path.toString())
                        .referenceType(refType)
                        .referenceId(refId)
                        .build()
        );

        return "Uploaded";
    }
}