package com.trailmate.trail.service;

import com.trailmate.trail.cloud.CloudStorageProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class S3ImageService {

    private final CloudStorageProvider cloudStorageProvider;
    private final String bucketName;

    public S3ImageService(CloudStorageProvider cloudStorageProvider,
                          @Value("${aws.s3.bucket-name}") String bucketName) {
        this.cloudStorageProvider = cloudStorageProvider;
        this.bucketName = bucketName;
    }

    public String uploadTrailImage(Long trailId, MultipartFile file) throws Exception {
        String key = "trails/" + trailId + "/" + file.getOriginalFilename();
        return cloudStorageProvider.uploadFile(bucketName, key, file.getBytes(), file.getContentType());
    }

    public byte[] downloadTrailImage(String key) {
        return cloudStorageProvider.downloadFile(bucketName, key);
    }

    public void deleteTrailImage(String key) {
        cloudStorageProvider.deleteFile(bucketName, key);
    }
}
