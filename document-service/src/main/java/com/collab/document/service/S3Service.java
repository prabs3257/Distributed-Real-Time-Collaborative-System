package com.collab.document.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.nio.charset.StandardCharsets;

@Service
public class S3Service {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.cdn.url}")
    private String cdnUrl;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public void uploadDocument(String key, String content) {
        PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/octet-stream")
                .build();

        s3Client.putObject(putOb, RequestBody.fromString(content, StandardCharsets.UTF_8));
    }

    public void uploadDocument(String key, byte[] content) {
        PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .contentType("application/octet-stream")
                .build();

        s3Client.putObject(putOb, RequestBody.fromBytes(content));
    }

    public String getDocumentUrl(String key) {
        // In production, this would return the CloudFront URL
        // For local dev, we might return the S3/LocalStack URL or a constructed CDN URL
        return cdnUrl + "/" + key;
    }
}
