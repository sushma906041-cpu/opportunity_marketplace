package com.platform.ecom.cart.controller;

import com.platform.ecom.cart.dto.request.AddCartItemRequest;
import com.platform.ecom.cart.dto.response.CartResponseDto;
import com.platform.ecom.cart.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public CartResponseDto getCart(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication
    ) {
        return cartService.getCart(websiteId, authentication);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponseDto addOpportunity(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @Valid @RequestBody AddCartItemRequest request
    ) {
        return cartService.addOpportunity(
                websiteId, authentication, request
        );
    }

    @DeleteMapping("/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication,
            @PathVariable Long itemId
    ) {
        cartService.removeItem(websiteId, authentication, itemId);
    }

    @DeleteMapping("/clear")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clearCart(
            @RequestAttribute("WEBSITE_ID") Long websiteId,
            Authentication authentication
    ) {
        cartService.clearCart(websiteId, authentication);
    }
}
