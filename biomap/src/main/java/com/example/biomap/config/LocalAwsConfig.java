package com.example.biomap.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AnonymousCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

@Configuration
@Profile("local")
public class LocalAwsConfig {

    @Bean
    public SqsClient sqsClient() {
        System.out.println("====== Creating MOCK SqsClient for local development ======");
        return SqsClient.builder()
                .credentialsProvider(AnonymousCredentialsProvider.create())
                .region(Region.AP_NORTHEAST_1)
                .endpointOverride(URI.create("http://localhost:8888"))
                .build();
    }

    @Bean
    public S3Client s3Client() {
        System.out.println("====== Creating MOCK S3Client for local development ======");
        return S3Client.builder()
                .credentialsProvider(AnonymousCredentialsProvider.create())
                .region(Region.AP_NORTHEAST_1)
                .endpointOverride(URI.create("http://localhost:9000")) // S3 mock 常用的 port
                .build();
    }
}