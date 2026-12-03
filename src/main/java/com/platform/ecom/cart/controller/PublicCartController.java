package main.java.com.platform.ecom.cart.controller;


import lombok.RequiredArgsConstructor;
import main.java.com.platform.ecom.cart.dto.CartItemRequestDto;
import main.java.com.platform.ecom.cart.dto.CartItemUpdateDto;
import main.java.com.platform.ecom.cart.dto.CartResponseDto;
import main.java.com.platform.ecom.cart.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public/stores/{storeKey}/cart")
@RequiredArgsConstructor
public class PublicCartController {

    private final CartService cartService;

    @GetMapping
    public ResponseEntity<CartResponseDto> getCart(
            @PathVariable String storeKey ,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                cartService.getCart(storeKey , userDetails)
        );
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponseDto> addItem(
            @PathVariable String storeKey,
            @RequestBody CartItemRequestDto request,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                cartService.addItem(storeKey, request , userDetails)
        );
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDto> updateItem(
            @PathVariable String storeKey,
            @PathVariable Long itemId,
            @RequestBody CartItemUpdateDto request ,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                cartService.updateItem(storeKey, itemId, request , userDetails)
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponseDto> removeItem(
            @PathVariable String storeKey,
            @PathVariable Long itemId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                cartService.removeItem(storeKey, itemId , userDetails)
        );
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(
            @PathVariable String storeKey,
            @AuthenticationPrincipal UserDetails userDetails) {

        cartService.clearCart(storeKey , userDetails);

        return ResponseEntity.noContent().build();
    }

}
