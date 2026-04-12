package com.trailmate.review.messaging;

import com.trailmate.review.config.SnsConfig;
import com.trailmate.review.entity.Review;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

@Service
@AllArgsConstructor
public class SnsNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(SnsNotificationService.class);

    private final SnsClient snsClient;
    private final SnsConfig snsConfig;

    public void sendNewReviewNotification(Review review) {
        try {
            String subject = "New Trail Review on TrailMate";
            String message = String.format(
                    "A new review has been submitted!\n\n" +
                    "Trail ID: %d\n" +
                    "Author: %s\n" +
                    "Rating: %d/5\n" +
                    "Comment: %s",
                    review.getTrailId(),
                    review.getAuthor(),
                    review.getRating(),
                    review.getComment()
            );

            PublishRequest request = PublishRequest.builder()
                    .topicArn(snsConfig.getTopicArn())
                    .subject(subject)
                    .message(message)
                    .build();

            snsClient.publish(request);
            logger.info("Sent SNS notification for review on trail: {}", review.getTrailId());
        } catch (Exception e) {
            logger.error("Failed to send SNS notification: {}", e.getMessage());
        }
    }
}
