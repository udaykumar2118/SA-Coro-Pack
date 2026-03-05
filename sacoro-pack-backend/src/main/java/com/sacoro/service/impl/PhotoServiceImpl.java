package com.sacoro.service.impl;

import com.sacoro.entity.PhotoAttachment;
import com.sacoro.entity.User;
import com.sacoro.repository.PhotoAttachmentRepository;
import com.sacoro.repository.UserRepository;
import com.sacoro.service.PhotoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PhotoServiceImpl implements PhotoService {

    private final PhotoAttachmentRepository photoRepository;
    private final UserRepository userRepository;

    private static final String UPLOAD_DIR = "uploads";

    
    @Override
    public PhotoAttachment upload(String referenceType,
                                  Long referenceId,
                                  MultipartFile file) {

        try {
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String email = SecurityContextHolder.getContext()
                    .getAuthentication()
                    .getName();

            User user = userRepository.findByEmail(email).orElse(null);

            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            Path filePath = Paths.get(UPLOAD_DIR, fileName);

            Files.copy(file.getInputStream(), filePath);

            PhotoAttachment photo = PhotoAttachment.builder()
                    .referenceType(referenceType)
                    .referenceId(referenceId)
                    .fileName(fileName)
                    .filePath(filePath.toString())
                    .fileUrl("/files/" + fileName)
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .uploadedBy(user) 
                    .build();

            return photoRepository.save(photo);

        } catch (Exception e) {
            throw new RuntimeException("Photo upload failed: " + e.getMessage());
        }
    }

    
    @Override
    public List<PhotoAttachment> getPhotos(String referenceType,
                                           Long referenceId) {

        return photoRepository
                .findByReferenceTypeAndReferenceId(referenceType, referenceId);
    }
}