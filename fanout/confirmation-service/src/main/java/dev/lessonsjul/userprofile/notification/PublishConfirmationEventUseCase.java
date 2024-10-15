package dev.lessonsjul.userprofile.notification;

import dev.lessonsjul.DependencyFactory;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import software.amazon.awssdk.services.sns.model.SnsException;

@Slf4j
public class PublishConfirmationEventUseCase {
    private final static String CONFIRMATION_TOPIC = System.getenv("TOPIC_ARN");

    public void publish(String message) {
        log.debug("Publishing confirmation event to topic: {}", CONFIRMATION_TOPIC);
        try (SnsClient snsClient = DependencyFactory.snsClient()){
            PublishRequest request = PublishRequest.builder( )
                    .message(message)
                    .topicArn(CONFIRMATION_TOPIC)
                    .build();

            PublishResponse result = snsClient.publish(request);
            log.info("{} Message sent. Status is {}", result.messageId(), result.sdkHttpResponse().statusCode());

        } catch (SnsException e) {
            log.error("Publishing Confirmation Event Failed due to {}", e.getMessage(), e);
            System.err.println(e.awsErrorDetails().errorMessage());
            System.exit(1);
        }
    }
}
