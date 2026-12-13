package com.platform.ecom.cart.service;

import com.platform.ecom.auth.entity.User;
import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.permission.WebsitePermissionService;
import com.platform.ecom.cart.dto.request.AddCartItemRequest;
import com.platform.ecom.cart.dto.response.CartItemResponseDto;
import com.platform.ecom.cart.dto.response.CartResponseDto;
import com.platform.ecom.cart.entity.Cart;
import com.platform.ecom.cart.entity.CartItem;
import com.platform.ecom.cart.repository.CartItemRepository;
import com.platform.ecom.cart.repository.CartRepository;
import com.platform.ecom.opportunity.entity.Opportunity;
import com.platform.ecom.opportunity.entity.OpportunityStatus;
import com.platform.ecom.opportunity.repository.OpportunityRepository;
import com.platform.ecom.website.website.access.WebsiteUserIdentity;
import com.platform.ecom.website.website.entity.Website;
import com.platform.ecom.website.website.repository.WebsiteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final WebsiteRepository websiteRepository;
    private final WebsitePermissionService websitePermissionService;

    public CartResponseDto getCart(
            Long websiteId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);
        requirePermission(websiteId, authentication, "cart.view_own");

        Cart cart = cartRepository
                .findByWebsite_IdAndUser_Id(websiteId, userId)
                .orElse(null);

        if (cart == null) {
            return new CartResponseDto(
                    null, websiteId, userId,
                    List.of(), 0, null, null
            );
        }

        List<CartItemResponseDto> items =
                cartItemRepository
                        .findAllByCart_IdOrderByCreatedAtDesc(cart.getId())
                        .stream()
                        .map(this::mapItem)
                        .toList();

        return mapCart(cart, items);
    }

    public CartResponseDto addOpportunity(
            Long websiteId,
            Authentication authentication,
            AddCartItemRequest request
    ) {
        Long userId = getUserId(authentication);
        requirePermission(websiteId, authentication, "cart.add_item");

        Opportunity opportunity = opportunityRepository
                .findByIdAndWebsite_IdAndStatus(
                        request.opportunityId(),
                        websiteId,
                        OpportunityStatus.PUBLISHED
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Published opportunity not found on this website"
                ));

        Cart cart = getOrCreateCart(websiteId, userId);

        boolean alreadyExists =
                cartItemRepository.existsByCart_IdAndOpportunity_Id(
                        cart.getId(),
                        opportunity.getId()
                );

        if (!alreadyExists) {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setOpportunity(opportunity);
            cartItemRepository.save(item);
        }

        return getCart(websiteId, authentication);
    }

    public void removeItem(
            Long websiteId,
            Authentication authentication,
            Long itemId
    ) {
        Long userId = getUserId(authentication);
        requirePermission(websiteId, authentication, "cart.remove_own");

        Cart cart = cartRepository
                .findByWebsite_IdAndUser_Id(websiteId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart not found"
                ));

        CartItem item = cartItemRepository
                .findByIdAndCart_Id(itemId, cart.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cart item not found"
                ));

        cartItemRepository.delete(item);
    }

    public void clearCart(
            Long websiteId,
            Authentication authentication
    ) {
        Long userId = getUserId(authentication);
        requirePermission(websiteId, authentication, "cart.clear_own");

        Cart cart = cartRepository
                .findByWebsite_IdAndUser_Id(websiteId, userId)
                .orElse(null);

        if (cart != null) {
            cartItemRepository.deleteAllByCart_Id(cart.getId());
        }
    }

    private Cart getOrCreateCart(Long websiteId, Long userId) {

        return cartRepository
                .findByWebsite_IdAndUser_Id(websiteId, userId)
                .orElseGet(() -> {
                    Website website = websiteRepository.findById(websiteId)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "Website not found"
                            ));

                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found"
                            ));

                    Cart cart = new Cart();
                    cart.setWebsite(website);
                    cart.setUser(user);

                    return cartRepository.save(cart);
                });
    }

    private CartResponseDto mapCart(
            Cart cart,
            List<CartItemResponseDto> items
    ) {
        return new CartResponseDto(
                cart.getId(),
                cart.getWebsite().getId(),
                cart.getUser().getId(),
                items,
                items.size(),
                cart.getCreatedAt(),
                cart.getUpdatedAt()
        );
    }

    private CartItemResponseDto mapItem(CartItem item) {
        Opportunity opportunity = item.getOpportunity();

        return new CartItemResponseDto(
                item.getId(),
                opportunity.getId(),
                opportunity.getTitle(),
                opportunity.getSlug(),
                opportunity.getShortDescription(),
                item.getCreatedAt()
        );
    }

    private Long getUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal()
                instanceof WebsiteUserIdentity identity)
                || identity.getUserId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authenticated website user required"
            );
        }

        return identity.getUserId();
    }

    private void requirePermission(
            Long websiteId,
            Authentication authentication,
            String permission
    ) {
        if (!websitePermissionService.hasPermission(
                websiteId, authentication, permission
        )) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Missing permission: " + permission
            );
        }
    }
}
