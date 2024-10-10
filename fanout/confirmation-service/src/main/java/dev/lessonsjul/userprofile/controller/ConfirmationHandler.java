package dev.lessonsjul.userprofile.controller;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.lessonsjul.userprofile.store.StoreProfileDataUseCase;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ConfirmationHandler implements RequestHandler<APIGatewayV2HTTPEvent, APIGatewayV2HTTPResponse> {

    @Override
    public APIGatewayV2HTTPResponse handleRequest(APIGatewayV2HTTPEvent input, Context context) {
        try {
            var mapper = new ObjectMapper();
            UserProfile userProfileData = mapper.readValue(input.getBody(), UserProfile.class);

            String accountId = new StoreProfileDataUseCase().store(userProfileData);

            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(200)
                    .withBody(String.format("""
                            {
                                "accountId": "%s",
                                "message": "Account was successfully created"
                            }
                            """, accountId))
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Confirmation Handler failed due to {}", e.getMessage());
            return APIGatewayV2HTTPResponse.builder()
                    .withStatusCode(400)
                    .withBody("Bad request: " + e.getMessage())
                    .build();
        }
    }
}
