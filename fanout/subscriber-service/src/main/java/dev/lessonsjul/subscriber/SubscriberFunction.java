package dev.lessonsjul.subscriber;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class SubscriberFunction implements RequestHandler<SQSEvent, Void> {

    private final String handlerName = System.getenv("HANDLER_NAME");

    @Override
    public Void handleRequest(SQSEvent input, Context context) {
        log.info("Subscriber Handler {} received request: {}", handlerName, input);

        input.getRecords()
                .stream()
                .parallel()
                .forEach(this::processMessage);
        return null;
    }

    private void processMessage(SQSEvent.SQSMessage record) {
        try {
            log.info("Subscriber Handler {}: Processed message {}", handlerName, record.getBody());

        } catch (Exception e) {
            log.error("Subscriber Handler {}: An error occurred {}", handlerName, record.getBody(), e);

            throw e;
        }
    }
}
