package com.chrisitstyle.mediscanflow.medicalplatform.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.Http;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.MinioException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Service
class SiloFileStorageService implements FileStorageService {

    private static final int PRESIGNED_URL_EXPIRY_MINUTES = 15;

    private final MinioClient internalSiloClient;
    private final MinioClient publicSiloClient;
    private final SiloProperties properties;

    SiloFileStorageService(
            @Qualifier("internalSiloClient") MinioClient internalSiloClient,
            @Qualifier("publicSiloClient") MinioClient publicSiloClient,
            SiloProperties properties
    ) {
        this.internalSiloClient = internalSiloClient;
        this.publicSiloClient = publicSiloClient;
        this.properties = properties;
    }

    @Override
    public byte[] download(String objectKey) {
        try (InputStream inputStream = internalSiloClient.getObject(
                GetObjectArgs.builder()
                        .bucket(properties.bucket())
                        .object(objectKey)
                        .build()
        )) {
            return inputStream.readAllBytes();
        } catch (MinioException | IOException exception) {
            throw new IllegalStateException(
                    "Could not download object from SILO: " + objectKey,
                    exception
            );
        }
    }

    @Override
    public void upload(String objectKey, MultipartFile file) {
        try {
            ensureBucketExists();

            internalSiloClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(properties.bucket())
                            .object(objectKey)
                            .stream(file.getInputStream(), file.getSize(), (long) -1)
                            .contentType(file.getContentType())
                            .build()
            );
        } catch (MinioException | IOException exception) {
            throw new IllegalStateException(
                    "Could not upload file to SILO: " + objectKey,
                    exception
            );
        }
    }

    @Override
    public String generatePresignedUrl(String objectKey) {
        try {
            return publicSiloClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Http.Method.GET)
                            .bucket(properties.bucket())
                            .object(objectKey)
                            .expiry(PRESIGNED_URL_EXPIRY_MINUTES, TimeUnit.MINUTES)
                            .build()
            );
        } catch (MinioException exception) {
            throw new IllegalStateException(
                    "Could not generate presigned URL for object: " + objectKey,
                    exception
            );
        }
    }

    @Override
    public void deleteIfExists(String objectKey) {
        try {
            internalSiloClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(properties.bucket())
                            .object(objectKey)
                            .build()
            );
        } catch (MinioException exception) {
            throw new IllegalStateException(
                    "Could not delete object from SILO: " + objectKey,
                    exception
            );
        }
    }

    private void ensureBucketExists() throws MinioException {
        boolean exists = internalSiloClient.bucketExists(
                BucketExistsArgs.builder()
                        .bucket(properties.bucket())
                        .build()
        );

        if (!exists) {
            internalSiloClient.makeBucket(
                    MakeBucketArgs.builder()
                            .bucket(properties.bucket())
                            .build()
            );
        }
    }
}