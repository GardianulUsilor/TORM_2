package com.example.rebuild.ejb;

import jakarta.ejb.LocalBean;
import jakarta.ejb.Stateless;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;

@Stateless
@LocalBean
public class S3StorageService {
    private static final Set<String> ALLOWED_TYPES = Set.of("image/jpeg", "image/png", "image/webp", "image/gif");
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    public String uploadCardImage(InputStream inputStream, long size, String contentType, String originalFilename,
            int userId) throws IOException {
        if (inputStream == null || size <= 0) {
            return null;
        }
        if (size > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("Image must be at most 5 MB.");
        }
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new IllegalArgumentException("Only JPG, PNG, GIF, or WEBP images are allowed.");
        }

        String bucketName = getRequiredSetting("APP_S3_BUCKET");
        String regionName = getRequiredSetting("APP_AWS_REGION");
        String objectKey = buildObjectKey(userId, originalFilename);

        try (S3Client s3Client = S3Client.builder().region(Region.of(regionName)).build()) {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .contentType(contentType)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, size));
        }

        return buildPublicUrl(bucketName, regionName, objectKey);
    }

    private String buildObjectKey(int userId, String originalFilename) {
        String safeName = originalFilename == null ? "image" : originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
        return "cards/user-" + userId + "/" + UUID.randomUUID() + "-" + safeName;
    }

    private String buildPublicUrl(String bucketName, String regionName, String objectKey) {
        return "https://" + bucketName + ".s3." + regionName + ".amazonaws.com/"
                + URLEncoder.encode(objectKey, StandardCharsets.UTF_8).replace("+", "%20").replace("%2F", "/");
    }

    private String getRequiredSetting(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required setting: " + key);
        }
        return value;
    }
}