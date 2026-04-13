package com.trailmate.trail.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.InputLogEvent;
import software.amazon.awssdk.services.cloudwatchlogs.model.PutLogEventsRequest;

import java.util.List;

@Service
public class AwsCloudWatchService {

    private static final Logger logger = LoggerFactory.getLogger(AwsCloudWatchService.class);

    private final CloudWatchLogsClient cloudWatchLogsClient;
    private final String logGroupName;

    public AwsCloudWatchService(CloudWatchLogsClient cloudWatchLogsClient,
                                @Value("${aws.cloudwatch.log-group}") String logGroupName) {
        this.cloudWatchLogsClient = cloudWatchLogsClient;
        this.logGroupName = logGroupName;
    }

    public void logEvent(String logStream, String message) {
        try {
            InputLogEvent logEvent = InputLogEvent.builder()
                    .timestamp(System.currentTimeMillis())
                    .message(message)
                    .build();

            PutLogEventsRequest request = PutLogEventsRequest.builder()
                    .logGroupName(logGroupName)
                    .logStreamName(logStream)
                    .logEvents(List.of(logEvent))
                    .build();

            cloudWatchLogsClient.putLogEvents(request);
        } catch (Exception e) {
            logger.warn("Failed to send log to CloudWatch: {}", e.getMessage());
        }
    }
}
