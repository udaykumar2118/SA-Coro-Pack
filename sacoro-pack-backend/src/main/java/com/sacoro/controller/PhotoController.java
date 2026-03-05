package com.sacoro.controller;

import com.sacoro.dto.ApiResponse;
import com.sacoro.entity.PhotoAttachment;
import com.sacoro.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/photos")
@RequiredArgsConstructor
public class PhotoController {

    private final PhotoService photoService;

    // upload
    @PostMapping("/upload")
    public ApiResponse<PhotoAttachment> upload(
            @RequestParam String referenceType,
            @RequestParam Long referenceId,
            @RequestParam MultipartFile file) {

        return ApiResponse.<PhotoAttachment>builder()
                .success(true)
                .message("Photo uploaded")
                .data(photoService.upload(referenceType, referenceId, file))
                .build();
    }

    // get photos
    @GetMapping
    public ApiResponse<List<PhotoAttachment>> getPhotos(
            @RequestParam String referenceType,
            @RequestParam Long referenceId) {

        return ApiResponse.<List<PhotoAttachment>>builder()
                .success(true)
                .message("Photos fetched")
                .data(photoService.getPhotos(referenceType, referenceId))
                .build();
    }
}