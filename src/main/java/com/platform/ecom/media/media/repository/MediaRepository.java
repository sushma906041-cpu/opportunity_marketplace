package com.platform.ecom.media.media.repository;

import com.platform.ecom.media.media.entity.Media;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MediaRepository
             extends JpaRepository<Media , Long> {

    Optional<Media> findByIdAndWebsite_Id(Long mediaId, Long websiteId);

    List<Media> findAllByWebsite_IdOrderByUploadedAtDesc(Long websiteId);

    List<Media> findAllByWebsite_IdAndUploadedBy_IdOrderByUploadedAtDesc(
            Long websiteId,
            Long userId
    );

    boolean existsByGoogleDriveFileId(String googleDriveFileId);
}
