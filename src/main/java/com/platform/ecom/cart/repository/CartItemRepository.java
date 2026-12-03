package main.java.com.platform.ecom.cart.repository;

import main.java.com.platform.ecom.cart.entity.Cart;
import main.java.com.platform.ecom.cart.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem , Long> {
    Optional<CartItem> findByIdAndCart(Long itemId, Cart cart);

    Optional<CartItem> findByCartAndProductId(
            Cart cart,
            Long productId
    );

    boolean existsByCartAndProductId(
            Cart cart,
            Long productId
    );
}
