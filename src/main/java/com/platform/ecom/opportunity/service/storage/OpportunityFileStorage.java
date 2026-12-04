package com.platform.ecom.opportunity.service.storage;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;

public  interface OpportunityFileStorage {

    String upload(
            MultipartFile file,
            String folderName
    ) throws IOException;

    InputStream download(String fileId) throws IOException;

    void delete(String fileId) throws IOException;
}
