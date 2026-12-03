package main.java.com.platform.ecom.cart.service;

import main.java.com.platform.ecom.auth.entity.User;
import main.java.com.platform.ecom.auth.repository.UserRepository;
import main.java.com.platform.ecom.cart.dto.CartItemRequestDto;
import main.java.com.platform.ecom.cart.dto.CartItemResponseDto;
import main.java.com.platform.ecom.cart.dto.CartItemUpdateDto;
import main.java.com.platform.ecom.cart.dto.CartResponseDto;
import main.java.com.platform.ecom.cart.entity.Cart;
import main.java.com.platform.ecom.cart.entity.CartItem;
import main.java.com.platform.ecom.cart.repository.CartItemRepository;
import main.java.com.platform.ecom.cart.repository.CartRepository;
import main.java.com.platform.ecom.inventory.entity.Inventory;
import main.java.com.platform.ecom.inventory.repository.InventoryRepository;
import main.java.com.platform.ecom.product.entity.Product;
import main.java.com.platform.ecom.product.repository.ProductRepository;
import main.java.com.platform.ecom.store.entity.Store;
import main.java.com.platform.ecom.store.entity.StoreStatus;
import main.java.com.platform.ecom.store.repository.StoreRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional( readOnly = true)
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            StoreRepository storeRepository,
            ProductRepository productRepository,
            InventoryRepository inventoryRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.storeRepository = storeRepository;
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
    }

    // ------------------------------------------------
    // STORE VALIDATION
    // ------------------------------------------------

    private Store checkStore(String storeKey) {

        Store store = storeRepository.findByStoreKey(storeKey)
                .orElseThrow(() ->
                        new RuntimeException("Store not found"));

        if (store.getStatus() != StoreStatus.ACTIVE) {
            throw new RuntimeException(
                    "Store is suspended or inactive"
            );
        }

        return store;
    }

    // ------------------------------------------------
    // CUSTOMER VALIDATION
    // ------------------------------------------------

    private User verifyUser(UserDetails userDetails) {

        if (userDetails == null) {
            throw new RuntimeException(
                    "Authentication required"
            );
        }

        User user = userRepository.findByEmail(
                userDetails.getUsername()
        ).orElseThrow(() ->
                new RuntimeException("User not found")
        );

        if (!userDetails.isEnabled() || !user.isEnabled()) {
            throw new RuntimeException(
                    "User is unavailable"
            );
        }

        return user;
    }

    // ------------------------------------------------
    // FIND OR CREATE CART
    // ------------------------------------------------

    private Cart findOrCreateCart(User user, Store store) {

        return cartRepository.findByUserAndStore(user, store)
                .orElseGet(() -> {
                    Cart cart = new Cart(user, store);
                    return cartRepository.save(cart);
                });
    }

    // ------------------------------------------------
    // GET CART
    // ------------------------------------------------

    @Transactional
    public CartResponseDto getCart(
            String storeKey,
            UserDetails userDetails
    ) {

        Store store = checkStore(storeKey);
        User user = verifyUser(userDetails);

        Cart cart = findOrCreateCart(user, store);

        return mapCart(cart);
    }

    // ------------------------------------------------
    // ADD ITEM
    // ------------------------------------------------

    @Transactional
    public CartResponseDto addItem(
            String storeKey,
            CartItemRequestDto request,
            UserDetails userDetails
    ) {

        Store store = checkStore(storeKey);
        User user = verifyUser(userDetails);

        Cart cart = findOrCreateCart(user, store);

        Product product = productRepository
                .findByIdAndStoreAndActiveTrue(
                        request.productId(),
                        store
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product not found or inactive"
                        )
                );

        Inventory inventory = inventoryRepository
                .findByProductId(product.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product inventory not found"
                        )
                );

        int available = inventory.getAvailableQuantity();

        if (request.quantity() > available) {
            throw new RuntimeException(
                    "Requested quantity exceeds available stock"
            );
        }

        main.java.com.platform.ecom.cart.entity.CartItem cartItem = cartItemRepository
                .findByCartAndProductId(
                        cart,
                        product.getId()
                )
                .orElse(null);

        if (cartItem != null) {

            int newQuantity =
                    cartItem.getQuantity() + request.quantity();

            if (newQuantity > available) {
                throw new RuntimeException(
                        "Requested quantity exceeds available stock"
                );
            }

            cartItem.setQuantity(newQuantity);

            cartItemRepository.save(cartItem);

        } else {

            CartItem newItem = new CartItem(
                    product,
                    request.quantity()
            );

            cart.addItem(newItem);

            cartRepository.save(cart);
        }

        return mapCart(cart);
    }

    // ------------------------------------------------
    // UPDATE ITEM QUANTITY
    // ------------------------------------------------

    @Transactional
    public CartResponseDto updateItem(
            String storeKey,
            Long itemId,
            CartItemUpdateDto request,
            UserDetails userDetails
    ) {

        Store store = checkStore(storeKey);
        User user = verifyUser(userDetails);

        Cart cart = cartRepository
                .findByUserAndStore(user, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findByIdAndCart(itemId, cart)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart item not found"
                        )
                );

        Product product = cartItem.getProduct();

        Inventory inventory = inventoryRepository
                .findByProductId(product.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Product inventory not found"
                        )
                );

        if (request.quantity() >
                inventory.getAvailableQuantity()) {

            throw new RuntimeException(
                    "Requested quantity exceeds available stock"
            );
        }

        cartItem.setQuantity(request.quantity());

        cartItemRepository.save(cartItem);

        return mapCart(cart);
    }

    // ------------------------------------------------
    // REMOVE ITEM
    // ------------------------------------------------

    @Transactional
    public CartResponseDto removeItem(
            String storeKey,
            Long itemId,
            UserDetails userDetails
    ) {

        Store store = checkStore(storeKey);
        User user = verifyUser(userDetails);

        Cart cart = cartRepository
                .findByUserAndStore(user, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart not found"
                        )
                );

        CartItem cartItem = cartItemRepository
                .findByIdAndCart(itemId, cart)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart item not found"
                        )
                );

        cart.removeItem(cartItem);

        cartRepository.save(cart);

        return mapCart(cart);
    }

    // ------------------------------------------------
    // CLEAR CART
    // ------------------------------------------------

    @Transactional
    public void clearCart(
            String storeKey,
            UserDetails userDetails
    ) {

        Store store = checkStore(storeKey);
        User user = verifyUser(userDetails);

        Cart cart = cartRepository
                .findByUserAndStore(user, store)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cart not found"
                        )
                );

        cart.getItems().clear();

        cartRepository.save(cart);
    }

    // ------------------------------------------------
    // DTO MAPPING
    // ------------------------------------------------

    private CartResponseDto mapCart(Cart cart) {

        List<CartItemResponseDto> itemDtos =
                new ArrayList<>();

        BigDecimal total = BigDecimal.ZERO;
        int totalItems = 0;

        for (CartItem item : cart.getItems()) {

            Product product = item.getProduct();

            Inventory inventory = inventoryRepository
                    .findByProductId(product.getId())
                    .orElse(null);

            int availableQuantity = inventory != null
                    ? inventory.getAvailableQuantity()
                    : 0;

            java.math.BigDecimal price = product.getPrice();

            java.math.BigDecimal subtotal = price.multiply(
                    BigDecimal.valueOf(item.getQuantity())
            );

            total = total.add(subtotal);
            totalItems += item.getQuantity();

            itemDtos.add(
                    new CartItemResponseDto(
                            item.getId(),
                            product.getId(),
                            product.getName(),
                            null, // Image mapping to be added
                            price,
                            item.getQuantity(),
                            availableQuantity,
                            subtotal
                    )
            );
        }

        return new CartResponseDto(
                cart.getId(),
                cart.getStore().getId(),
                cart.getStore().getName(),
                itemDtos,
                totalItems,
                total
        );
    }
}
