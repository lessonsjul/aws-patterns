# Fanout Pattern implementation using AWS Components

## Run infrastructure locally
**Required tools:**
* Docker ([install](https://docs.docker.com/get-docker/))
* docker-compose ([install](https://docs.docker.com/compose/install/))
* Samlocal ([install](https://docs.localstack.cloud/user-guide/integrations/aws-sam/#usage))
* Apache Maven ([install](https://maven.apache.org/))

1. Run this command once if container is not started:
```shell
docker-compose up -d
```
2. Package confirmation service application to have jar file for deploying on AWS:
```shell
mvn clean -f confirmation-service clean package
```
3. Deploy created jar file into AWS:
```shell
samlocal deploy -t template.yml --config-file samconfig.toml
```
OR if you want to specify custom values for dynamo table and your region use following script:
```shell
samlocal deploy -t template.yml \
                --config-file samconfig.toml \
                --parameter-overrides UserProfilesTableName=<your-desirable-table-name>\
                                      AwsRegion=<your-aws-region>
```
4. Started Gateway API to test:
```shell
samlocal local start-api -t template.yml
```

## Testing

```shell
curl --request POST -sL \
     --url 'http://127.0.0.1:3000/register' \
     --header 'Content-Type: application/json' \
     --data-raw '{
        "name": "new-test-user",
        "username": "test123",
        "surname": "testSurname",
        "email": "testing@email.com"
    }'
```
Now you can check the logs by following command:
```shell
samlocal logs --stack-name fanout-pattern --region <your-aws-region>
```