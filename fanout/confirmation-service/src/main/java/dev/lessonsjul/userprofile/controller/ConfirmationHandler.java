package dev.lessonsjul.userprofile.controller;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.lessonsjul.userprofile.notification.PublishConfirmationEventUseCase;
import dev.lessonsjul.userprofile.store.StoreProfileDataUseCase;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class ConfirmationHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    private final ObjectMapper mapper;
    private final StoreProfileDataUseCase storeProfileDataUseCase;
    private final PublishConfirmationEventUseCase publishConfirmationEventUseCase;

    public ConfirmationHandler() {
        mapper = new ObjectMapper();
        storeProfileDataUseCase = new StoreProfileDataUseCase();
        publishConfirmationEventUseCase = new PublishConfirmationEventUseCase();
    }

    public ConfirmationHandler(ObjectMapper mapper, StoreProfileDataUseCase storeProfileDataUseCase, PublishConfirmationEventUseCase publishConfirmationEventUseCase) {
        this.mapper = mapper;
        this.storeProfileDataUseCase = storeProfileDataUseCase;
        this.publishConfirmationEventUseCase = publishConfirmationEventUseCase;
    }

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent input, Context context) {
        log.info("Confirmation Handler received request: {}", input);
        try {
            UserProfile userProfileData = mapper.readValue(input.getBody(), UserProfile.class);

            UserProfile savedProfile = storeProfileDataUseCase.store(userProfileData);

            publishConfirmationEventUseCase.publish(mapper.writeValueAsString(savedProfile));

            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(200)
                    .withHeaders(Map.of("Content-Type", "application/json"))
                    .withBody(String.format("""
                            {
                                "accountId": "%s",
                                "message": "Account was successfully created"
                            }
                            """, savedProfile.accountId()))
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Confirmation Handler failed due to {}", e.getMessage(), e);
            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(400)
                    .withBody("Bad request: " + e.getMessage())
                    .build();
        } catch (Exception e) {
            log.error("Confirmation Handler failed due to {}", e.getMessage(), e);
            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(500)
                    .build();
        }
    }
}
