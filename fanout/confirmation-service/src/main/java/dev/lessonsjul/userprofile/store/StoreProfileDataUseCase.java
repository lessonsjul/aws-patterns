package dev.lessonsjul.userprofile.store;

import dev.lessonsjul.DependencyFactory;
import dev.lessonsjul.userprofile.controller.UserProfile;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.UUID;

@Slf4j
public class StoreProfileDataUseCase {

    public UserProfile store(UserProfile userProfileData) {
        log.info("Store user profile data: {}", userProfileData);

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
        requestTable.putItem(entity);

        log.info("Store user profile data successfully: {}", userProfileData);

        return new UserProfile(
                entity.accountId(),
                userProfileData.name(),
                userProfileData.username(),
                userProfileData.surname(),
                userProfileData.email()
        );
    }
}