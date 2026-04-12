package com.trailmate.trail.cloud;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class CloudProviderConfig {

    @Bean
    public CloudStorageProvider cloudStorageProvider(S3Client s3Client) {
        return new AwsS3Provider(s3Client);
    }
}
