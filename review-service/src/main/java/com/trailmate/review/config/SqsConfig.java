package com.trailmate.review.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class SqsConfig {

    @Value("${aws.sqs.queue-name}")
    private String queueName;
}
