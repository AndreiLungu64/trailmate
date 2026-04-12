package com.trailmate.review.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trailmate.review.config.SqsConfig;
import com.trailmate.review.entity.Review;
import io.awspring.cloud.sqs.operations.SqsTemplate;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class SqsMessageSender {

    private static final Logger logger = LoggerFactory.getLogger(SqsMessageSender.class);

    private final SqsTemplate sqsTemplate;
    private final SqsConfig sqsConfig;
    private final ObjectMapper objectMapper;

    public void sendReviewMessage(Review review) {
        try {
            String messageBody = objectMapper.writeValueAsString(review);
            sqsTemplate.send(sqsConfig.getQueueName(), messageBody);
            logger.info("Sent review message to SQS queue: {}", sqsConfig.getQueueName());
        } catch (Exception e) {
            logger.error("Failed to send message to SQS: {}", e.getMessage());
        }
    }
}
