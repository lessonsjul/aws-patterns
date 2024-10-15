package dev.lessonsjul;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.http.crt.AwsCrtHttpClient;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.sns.SnsClient;

import java.net.URI;

public class DependencyFactory {

    public static DynamoDbEnhancedClient dynamoClient() {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(createDynamoClient())
                .build();
    }

    private static DynamoDbClient createDynamoClient() {
        return DynamoDbClient.builder()
                .endpointOverride(URI.create("http://host.docker.internal:4566"))
                .httpClientBuilder(AwsCrtHttpClient.builder())
                .credentialsProvider(() -> AwsBasicCredentials.create("dummy", "dummy"))
                .region(Region.of(System.getenv("REGION")))
                .build();
    }

    public static SnsClient snsClient() {
        return SnsClient.builder()
                .endpointOverride(URI.create("http://host.docker.internal:4566"))
                .httpClientBuilder(AwsCrtHttpClient.builder())
                .credentialsProvider(() -> AwsBasicCredentials.create("dummy", "dummy"))
                .region(Region.of(System.getenv("REGION")))
                .build();
    }
}
