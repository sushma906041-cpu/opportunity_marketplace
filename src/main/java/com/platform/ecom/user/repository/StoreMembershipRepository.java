package main.java.com.platform.ecom.user.repository;

import main.java.com.platform.ecom.user.entity.StoreMembership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StoreMembershipRepository extends JpaRepository<StoreMembership, Long> {
    Optional<StoreMembership> findByUser_IdAndStore_Id(
            Long userId,
            Long storeId
    );

    Optional<StoreMembership> findByUser_IdAndStore_StoreKey(
            Long userId,
            String storeKey
    );

        List<StoreMembership> findAllByUser_Id(Long userId);

    boolean existsByUser_IdAndStore_Id(
            Long userId,
            Long storeId
    );

}
