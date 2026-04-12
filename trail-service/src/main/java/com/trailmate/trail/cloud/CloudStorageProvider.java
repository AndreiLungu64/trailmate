package com.trailmate.trail.cloud;

public interface CloudStorageProvider {

    String uploadFile(String bucketName, String key, byte[] data, String contentType);

    byte[] downloadFile(String bucketName, String key);

    void deleteFile(String bucketName, String key);

    String getFileUrl(String bucketName, String key);
}
