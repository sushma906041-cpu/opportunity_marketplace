package main.java.com.platform.ecom.store.repository;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StoreRepository extends JpaRepository<Store
        , Long> {

    Optional<User> findByEmail(String email);

    Optional<Store> findByStoreKey(String storeKey);

    Optional<Store> findBySlug(String slug);

    Optional<Store> findByDomain(String domain);

    boolean existsBySlug(String slug);

    boolean existsByDomain(String domain);

    boolean existsBySlugAndIdNot(String slug, Long id);

    boolean existsByDomainAndIdNot(String domain, Long id);
}
