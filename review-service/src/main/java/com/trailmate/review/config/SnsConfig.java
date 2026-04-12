package com.trailmate.review.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class SnsConfig {

    @Value("${aws.sns.topic-arn}")
    private String topicArn;
}
