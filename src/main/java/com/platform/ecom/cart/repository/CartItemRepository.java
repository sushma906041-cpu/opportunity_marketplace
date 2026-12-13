package com.platform.ecom.cart.repository;

import com.platform.ecom.cart.entity.Cart;
import com.platform.ecom.cart.entity.CartItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem , Long> {

    // Get all items belonging to a cart
    @EntityGraph(attributePaths = {"opportunity"})
    List<CartItem> findAllByCart_IdOrderByCreatedAtDesc(
            Long cartId
    );

    // Find a particular cart item
    @EntityGraph(attributePaths = {"opportunity"})
    Optional<CartItem> findByIdAndCart_Id(
            Long itemId,
            Long cartId
    );

    // Find an opportunity already added to a cart
    Optional<CartItem> findByCart_IdAndOpportunity_Id(
            Long cartId,
            Long opportunityId
    );

    // Check whether an opportunity is already in the cart
    boolean existsByCart_IdAndOpportunity_Id(
            Long cartId,
            Long opportunityId
    );

    // Remove a particular opportunity from a cart
    void deleteByCart_IdAndOpportunity_Id(
            Long cartId,
            Long opportunityId
    );

    // Remove all items from a cart
    void deleteAllByCart_Id(
            Long cartId
    );

    // Count cart items
    long countByCart_Id(
            Long cartId
    );
}
