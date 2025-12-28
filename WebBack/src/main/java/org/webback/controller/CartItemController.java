package org.webback.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.webback.entity.CartItem;
import org.webback.service.CartItemService;
import org.webback.util.JwtUtil;

import java.util.List;

@RestController
@RequestMapping("/cart")
public class CartItemController {

    private final CartItemService cartItemService;
    private final JwtUtil jwtUtil;

    public CartItemController(CartItemService cartItemService, JwtUtil jwtUtil) {
        this.cartItemService = cartItemService;
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/user")
    public ResponseEntity<?> getCartByUser(@RequestHeader("Authorization") String tokenHeader) {
        return handleWithUserId(tokenHeader, userId ->
                ResponseEntity.ok(cartItemService.getCartItemsByUserId(userId))
        );
    }

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestBody CartItem cartItem
    ) {
        return handleWithUserId(tokenHeader, userId -> {
            cartItem.getUser().setId(userId);
            return ResponseEntity.ok(cartItemService.addToCart(cartItem));
        });
    }

    @DeleteMapping("/remove")
    public ResponseEntity<?> removeFromCart(
            @RequestHeader("Authorization") String tokenHeader,
            @RequestParam Long bookId
    ) {
        return handleWithUserId(tokenHeader, userId -> {
            cartItemService.removeFromCart(userId, bookId);
            return ResponseEntity.ok("Removed");
        });
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(@RequestHeader("Authorization") String tokenHeader) {
        return handleWithUserId(tokenHeader, userId -> {
            cartItemService.clearCart(userId);
            return ResponseEntity.ok("Cleared");
        });
    }

    // ✅ 公共方法抽取
    private ResponseEntity<?> handleWithUserId(String tokenHeader, java.util.function.Function<Long, ResponseEntity<?>> handler) {
        String token = tokenHeader.replace("Bearer ", "");
        if (!jwtUtil.isTokenValid(token)) {
            return ResponseEntity.status(401).body("Invalid token");
        }
        Long userId = Long.parseLong(jwtUtil.parseToken(token).getBody().get("userId").toString());
        return handler.apply(userId);
    }
}
