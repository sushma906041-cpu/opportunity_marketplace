package com.platform.ecom.cart.repository;


import com.platform.ecom.auth.entity.User;
import com.platform.ecom.cart.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart , Long> {

    // Get the current user's cart for a particular website
    Optional<Cart> findByWebsite_IdAndUser_Id(
            Long websiteId,
            Long userId
    );

    // Get a cart only if it belongs to the specified website and user
    Optional<Cart> findByIdAndWebsite_IdAndUser_Id(
            Long cartId,
            Long websiteId,
            Long userId
    );

    // Check whether the user already has a cart on this website
    boolean existsByWebsite_IdAndUser_Id(
            Long websiteId,
            Long userId
    );

    // Delete a particular user's cart on a particular website
    void deleteByWebsite_IdAndUser_Id(
            Long websiteId,
            Long userId
    );

}
