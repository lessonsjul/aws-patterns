package dev.lessonsjul.userprofile.store;

import lombok.Builder;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbImmutable;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

@DynamoDbImmutable(builder = UserProfileEntity.UserProfileEntityBuilder.class)
@Builder
public record UserProfileEntity(
        @DynamoDbPartitionKey
        String accountId,
        String name,
        String username,
        String surname,
        String email
) {
}