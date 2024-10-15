package dev.lessonsjul.userprofile.controller;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.lessonsjul.userprofile.notification.PublishConfirmationEventUseCase;
import dev.lessonsjul.userprofile.store.StoreProfileDataUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ConfirmationHandlerTest {

    private static final String ACCOUNT_ID = "AccountID";
    @Mock
    private StoreProfileDataUseCase storeProfileDataUseCase;
    @Mock
    private PublishConfirmationEventUseCase publishConfirmationEventUseCase;

    private final ObjectMapper mapper = new ObjectMapper();

    private ConfirmationHandler underTest;

    @BeforeEach
    void setUp() {
        underTest = new ConfirmationHandler(mapper, storeProfileDataUseCase, publishConfirmationEventUseCase);
    }

    @Test
    void testSuccess() throws JsonProcessingException {
        String requestBody = """
                {
                    "name": "new-test-user",
                    "username": "test123",
                    "surname": "testSurname",
                    "email": "testing@email.com"
                }
                """;
        var request = APIGatewayV2HTTPEvent.builder()
                .withBody(requestBody)
                .withHeaders(Map.of("Content-Type", "application/json"))
                .build();

        UserProfile savedProfile = new UserProfile(
                ACCOUNT_ID,
                "dummy",
                "dummy",
                "dummy",
                "dummy"
        );
        when(storeProfileDataUseCase.store(any())).thenReturn(savedProfile);

        var response = underTest.handleRequest(request, null);

        verify(publishConfirmationEventUseCase).publish("""
                {"accountId":"AccountID","name":"dummy","username":"dummy","surname":"dummy","email":"dummy"}""");

        TestResponse responseBody = mapper.readValue(response.getBody(), TestResponse.class);
        assertEquals(ACCOUNT_ID, responseBody.accountId);
    }

    private record TestResponse(
            String accountId,
            String message
    ) {
    }
}