package main.java.com.platform.ecom.cart.repository;


import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.cart.entity.Cart;
import main.java.com.platform.ecom.store.entity.Store;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart , Long> {

    Optional<Cart> findByUserAndStore(User user, Store store);

    Optional<Cart> findByIdAndUserAndStore(
            Long cartId,
            User user,
            Store store
    );

    boolean existsByUserAndStore(User user, Store store);
}
