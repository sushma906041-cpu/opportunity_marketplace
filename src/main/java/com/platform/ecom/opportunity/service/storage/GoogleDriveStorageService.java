package com.platform.ecom.opportunity.service.storage;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.InputStreamContent;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.FileList;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.UserCredentials;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.GeneralSecurityException;
import java.util.Collections;

@Service
public class GoogleDriveStorageService implements OpportunityFileStorage {

    private static final String FOLDER_MIME_TYPE =
            "application/vnd.google-apps.folder";

    private final String clientId;
    private final String clientSecret;
    private final String refreshToken;
    private final String applicationName;
    private final String rootFolderName;

    private Drive drive;
    private String rootFolderId;

    public GoogleDriveStorageService(
            @Value("${google.drive.client-id}") String clientId,
            @Value("${google.drive.client-secret}") String clientSecret,
            @Value("${google.drive.refresh-token}") String refreshToken,
            @Value("${google.drive.application-name}") String applicationName,
            @Value("${google.drive.root-folder-id:}") String rootFolderId,
            @Value("${google.drive.root-folder-name}") String rootFolderName
    ) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
        this.applicationName = applicationName;
        this.rootFolderId = rootFolderId;
        this.rootFolderName = rootFolderName;
    }

    private synchronized Drive getDrive() throws IOException {

        if (drive != null) {
            return drive;
        }

        try {
            UserCredentials credentials = UserCredentials.newBuilder()
                    .setClientId(clientId)
                    .setClientSecret(clientSecret)
                    .setRefreshToken(refreshToken)
                    .build();

            credentials = (UserCredentials) credentials
                    .createScoped(
                            Collections.singleton(DriveScopes.DRIVE_FILE)
                    );

            drive = new Drive.Builder(
                    GoogleNetHttpTransport.newTrustedTransport(),
                    GsonFactory.getDefaultInstance(),
                    new HttpCredentialsAdapter(credentials)
            )
                    .setApplicationName(applicationName)
                    .build();

            return drive;

        } catch (GeneralSecurityException ex) {
            throw new IOException(
                    "Could not initialize Google Drive security", ex
            );
        }
    }

    @Override
    public String upload(
            MultipartFile file,
            String folderName
    ) throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IOException("Cannot upload an empty file.");
        }

        String parentFolderId = getOrCreateFolder(folderName);

        File metadata = new File();
        metadata.setName(file.getOriginalFilename());
        metadata.setMimeType(file.getContentType());
        metadata.setParents(
                Collections.singletonList(parentFolderId)
        );

        try (InputStream inputStream = file.getInputStream()) {

            InputStreamContent mediaContent = new InputStreamContent(
                    file.getContentType(),
                    inputStream
            );

            mediaContent.setLength(file.getSize());

            File uploadedFile = getDrive()
                    .files()
                    .create(metadata, mediaContent)
                    .setFields("id")
                    .execute();

            System.out.println(
                    "File uploaded to Google Drive. File ID: "
                            + uploadedFile.getId()
            );

            return uploadedFile.getId();
        }
    }

    @Override
    public InputStream download(String fileId) throws IOException {

        if (fileId == null || fileId.isBlank()) {
            throw new IOException(
                    "Google Drive file ID is required."
            );
        }

        return getDrive()
                .files()
                .get(fileId)
                .executeMediaAsInputStream();
    }

    @Override
    public void delete(String fileId) throws IOException {

        if (fileId == null || fileId.isBlank()) {
            throw new IOException(
                    "Google Drive file ID is required."
            );
        }

        getDrive()
                .files()
                .delete(fileId)
                .execute();

        System.out.println(
                "Google Drive file deleted: " + fileId
        );
    }

    private synchronized String getOrCreateFolder(
            String folderName
    ) throws IOException {

        if (folderName == null || folderName.isBlank()) {
            throw new IOException("Folder name is required.");
        }

        String parentId = getOrCreateRootFolder();

        String escapedName = folderName
                .replace("\\", "\\\\")
                .replace("'", "\\'");

        String query = "'" + parentId + "' in parents"
                + " and name = '" + escapedName + "'"
                + " and mimeType = '" + FOLDER_MIME_TYPE + "'"
                + " and trashed = false";

        FileList result = getDrive()
                .files()
                .list()
                .setQ(query)
                .setSpaces("drive")
                .setPageSize(1)
                .setFields("files(id,name)")
                .execute();

        if (result.getFiles() != null
                && !result.getFiles().isEmpty()) {

            return result.getFiles().get(0).getId();
        }

        File folderMetadata = new File();
        folderMetadata.setName(folderName);
        folderMetadata.setMimeType(FOLDER_MIME_TYPE);
        folderMetadata.setParents(
                Collections.singletonList(parentId)
        );

        File createdFolder = getDrive()
                .files()
                .create(folderMetadata)
                .setFields("id")
                .execute();

        return createdFolder.getId();
    }

    private synchronized String getOrCreateRootFolder()
            throws IOException {

        if (rootFolderId != null && !rootFolderId.isBlank()) {
            return rootFolderId;
        }

        File rootMetadata = new File();
        rootMetadata.setName(rootFolderName);
        rootMetadata.setMimeType(FOLDER_MIME_TYPE);

        File createdRoot = getDrive()
                .files()
                .create(rootMetadata)
                .setFields("id")
                .execute();

        rootFolderId = createdRoot.getId();

        System.out.println(
                "Google Drive root folder created. "
                        + "Configure this ID as GOOGLE_DRIVE_ROOT_FOLDER_ID: "
                        + rootFolderId
        );

        return rootFolderId;
    }
}

