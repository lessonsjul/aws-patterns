# Fanout Pattern implementation using AWS Components

This repository contains all the necessary configurations to deploy AWS components for implementing the Fanout Pattern using a SAM (Serverless Application Model) template. It uses LocalStack to simulate AWS cloud services locally, enabling you to develop and test the setup without needing access to the actual AWS cloud.

Detailed explanation about this pattern you can find in [Medium Article](https://medium.com/@julieee8909/fanout-architectural-pattern-overview-and-aws-implementation-552847d3acca) written by me. 

## Run infrastructure locally
**Required tools:**
* Docker ([install](https://docs.docker.com/get-docker/))
* docker-compose ([install](https://docs.docker.com/compose/install/))
* Samlocal ([install](https://docs.localstack.cloud/user-guide/integrations/aws-sam/#usage))

There are two option to start infrastructure: first (automatic) and second (manual). 

### Automatic script supports macOS, Linux systems
1. Run this command to start Localstack once if it is not started:
```shell
docker-compose up -d
```
2. Run deployment script:
```shell
/bin/bash ./deploy.sh
```

### Manual approach
1. Run this command to start Localstack once if it is not started:
```shell
docker-compose up -d
```
2. Package confirmation service application to have jar file for deploying on AWS:
```shell
mvn -f confirmation-service clean package
mvn -f subscriber-service clean package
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

For testing the whole process it is necessary to make a POST request to `/register` endpoint:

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
After running the endpoint you can check the logs by following command:
```shell
samlocal logs --stack-name fanout-pattern --region <your-aws-region>
```

## Cleanup
To keep you machine clean it is necessary to stop and remove localstack container together with volume:
```shell
docker-compose down -v
```
and after remove `volume` folder that was created by docker-compose script