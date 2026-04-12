package com.trailmate.review.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trailmate.review.entity.Review;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class SqsMessageListener {

    private static final Logger logger = LoggerFactory.getLogger(SqsMessageListener.class);

    private final SnsNotificationService snsNotificationService;
    private final ObjectMapper objectMapper;

    @SqsListener("${aws.sqs.queue-name}")
    public void receiveReviewMessage(String message) {
        try {
            Review review = objectMapper.readValue(message, Review.class);
            logger.info("Received review from SQS for trail: {}", review.getTrailId());
            snsNotificationService.sendNewReviewNotification(review);
        } catch (Exception e) {
            logger.error("Failed to process SQS message: {}", e.getMessage());
        }
    }
}
