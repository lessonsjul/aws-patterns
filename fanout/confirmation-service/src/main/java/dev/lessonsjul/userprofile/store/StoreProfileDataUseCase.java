package dev.lessonsjul.userprofile.store;

import dev.lessonsjul.DependencyFactory;
import dev.lessonsjul.userprofile.controller.UserProfile;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;

import java.util.UUID;

public class StoreProfileDataUseCase {

    public String store(UserProfile userProfileData) {
        DynamoDbEnhancedClient client = DependencyFactory.dynamoClient();
        var entity = UserProfileEntity.builder()
                .accountId(UUID.randomUUID().toString())
                .name(userProfileData.name())
                .surname(userProfileData.surname())
                .email(userProfileData.email())
                .username(userProfileData.username())
                .build();

        DynamoDbTable<UserProfileEntity> requestTable = client
                .table(System.getenv("ACCOUNTS_TABLE_NAME"), TableSchema.fromImmutableClass(UserProfileEntity.class));
        var savedResponse = requestTable.putItemWithResponse(PutItemEnhancedRequest.builder(UserProfileEntity.class).item(entity).build());

        return savedResponse.attributes().accountId();
    }
}