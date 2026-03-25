package com.demo.web.util;

import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;
import java.io.InputStream;

public class CloudStorageUtil {

    private static S3Client s3Client;
    private static String bucketName;
    private static String regionName;
    private static boolean enabled;

    static {
        // AWS credentials map automatically from ENV: AWS_ACCESS_KEY_ID & AWS_SECRET_ACCESS_KEY
        bucketName = System.getenv("AWS_S3_BUCKET");
        regionName = System.getenv("AWS_REGION") != null ? System.getenv("AWS_REGION") : "us-east-1";

        if (bucketName != null && !bucketName.isEmpty()) {
            s3Client = S3Client.builder()
                .region(Region.of(regionName))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
            enabled = true;
            System.out.println("AWS S3 Enabled for bucket: " + bucketName);
        } else {
            enabled = false;
            System.err.println("AWS_S3_BUCKET env variable not set. Running in local fallback mode.");
        }
    }

    /**
     * Uploads media using an InputStream.
     * @param inputStream the data
     * @param fileName a unique unique filename (e.g., UUID + extension)
     * @param contentType image/png, image/jpeg, video/mp4, etc.
     * @return Full Public URL path to the AWS S3 resource, or local path if fallback.
     */
    public static String uploadFile(InputStream inputStream, String fileName, String contentType) throws Exception {
        if (!enabled) {
            return "local_uploads/" + fileName; 
        }

        PutObjectRequest putOb = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .contentType(contentType)
                .build();
        
        s3Client.putObject(putOb, RequestBody.fromInputStream(inputStream, inputStream.available()));

        return "https://" + bucketName + ".s3." + regionName + ".amazonaws.com/" + fileName;
    }
}
