package com.demo.web.util;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import java.io.InputStream;

public class CloudStorageUtil {

    private static Storage storage;
    private static String bucketName;
    private static boolean enabled;

    static {
        // Read configuration from env payload
        bucketName = System.getenv("GCS_BUCKET_NAME");
        if (bucketName != null && !bucketName.isEmpty()) {
            storage = StorageOptions.getDefaultInstance().getService();
            enabled = true;
            System.out.println("GCS Enabled for bucket: " + bucketName);
        } else {
            enabled = false;
            System.err.println("GCS_BUCKET_NAME env variable not set. Running in local fallback mode (Not recommended for production).");
        }
    }

    /**
     * Uploads media using an InputStream.
     * @param inputStream the data
     * @param fileName a unique unique filename (e.g., UUID + extension)
     * @param contentType image/png, image/jpeg, video/mp4, etc.
     * @return Full Public URL path to the GCS resource, or local path if fallback.
     */
    public static String uploadFile(InputStream inputStream, String fileName, String contentType) throws Exception {
        if (!enabled) {
            // Local fallback logic (stubbed for illustration - avoid invoking this when in GCP)
            return "local_uploads/" + fileName; 
        }

        BlobId blobId = BlobId.of(bucketName, fileName);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType(contentType).build();
        
        storage.createFrom(blobInfo, inputStream);

        // Standard public URL for GCS bucket objects
        return "https://storage.googleapis.com/" + bucketName + "/" + fileName;
    }
}
