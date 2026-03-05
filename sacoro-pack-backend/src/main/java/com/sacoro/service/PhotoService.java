package com.sacoro.service;

import com.sacoro.entity.PhotoAttachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PhotoService {

    // ✅ upload single file
    PhotoAttachment upload(String referenceType,
                           Long referenceId,
                           MultipartFile file);

    // ✅ fetch photos by reference
    List<PhotoAttachment> getPhotos(String referenceType,
                                    Long referenceId);
}