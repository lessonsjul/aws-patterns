package dev.lessonsjul.userprofile.controller;

import com.amazonaws.services.lambda.runtime.events.APIGatewayV2HTTPEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.lessonsjul.userprofile.store.StoreProfileDataUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ConfirmationHandlerTest {

    private static final String ACCOUNT_ID = "AccountID";
    @Mock
    private StoreProfileDataUseCase storeProfileDataUseCase;

    private final ObjectMapper mapper = new ObjectMapper();

    private ConfirmationHandler underTest;

    @BeforeEach
    void setUp() {
        underTest = new ConfirmationHandler(mapper, storeProfileDataUseCase);
    }

    @Test
    void testSuccess() throws JsonProcessingException {
        var request = APIGatewayV2HTTPEvent.builder()
                .withBody("""
                        {
                            "name": "new-test-user",
                            "username": "test123",
                            "surname": "testSurname",
                            "email": "testing@email.com"
                        }
                        """)
                .withHeaders(Map.of("Content-Type", "application/json"))
                .build();

        when(storeProfileDataUseCase.store(any())).thenReturn(ACCOUNT_ID);

        var response = underTest.handleRequest(request, null);

        TestResponse responseBody = mapper.readValue(response.getBody(), TestResponse.class);
        assertEquals(ACCOUNT_ID, responseBody.accountId);
    }

    private record TestResponse(
            String accountId,
            String message
    ) {
    }
}