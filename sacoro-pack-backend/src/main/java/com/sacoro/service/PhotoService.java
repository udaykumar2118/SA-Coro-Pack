package com.sacoro.service;

import com.sacoro.entity.PhotoAttachment;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PhotoService {

    PhotoAttachment upload(String referenceType,
                           Long referenceId,
                           MultipartFile file);

    List<PhotoAttachment> getPhotos(String referenceType,
                                    Long referenceId);
}