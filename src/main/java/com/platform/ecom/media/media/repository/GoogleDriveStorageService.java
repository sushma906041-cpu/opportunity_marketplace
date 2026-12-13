package com.platform.ecom.media.media.repository;

import org.springframework.stereotype.Service;

import com.google.api.client.http.InputStreamContent;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

@Service
public class GoogleDriveStorageService {

    private final Drive drive;

    public GoogleDriveStorageService(Drive drive) {
        this.drive = drive;
    }

    public GoogleDriveUploadResult upload(
            MultipartFile multipartFile
    ) throws IOException {

        String fileName = multipartFile.getOriginalFilename();

        String contentType = multipartFile.getContentType();

        if (contentType == null || contentType.isBlank()) {
            contentType = "application/octet-stream";
        }

        File metadata = new File();
        metadata.setName(fileName);
        metadata.setMimeType(contentType);

        try (InputStream inputStream = multipartFile.getInputStream()) {

            InputStreamContent mediaContent =
                    new InputStreamContent(contentType, inputStream);

            mediaContent.setLength(multipartFile.getSize());

            File uploadedFile = drive.files()
                    .create(metadata, mediaContent)
                    .setFields("id,name,mimeType,size,webViewLink")
                    .execute();

            return new GoogleDriveUploadResult(
                    uploadedFile.getId(),
                    uploadedFile.getWebViewLink()
            );
        }
    }

    public InputStream download(String fileId) throws IOException {

        return drive.files()
                .get(fileId)
                .executeMediaAsInputStream();
    }

    public void delete(String fileId) throws IOException {

        drive.files()
                .delete(fileId)
                .execute();
    }

    public record GoogleDriveUploadResult(
            String fileId,
            String webViewLink
    ) {}
}
