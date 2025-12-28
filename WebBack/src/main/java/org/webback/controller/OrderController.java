package org.webback.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.webback.dto.CartItemDTO;
import org.webback.entity.Order;
import org.webback.service.OrderService;
import org.webback.service.UserService;
import org.webback.util.JwtUtil;
import org.webback.util.AuthUtil;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AuthUtil authUtil;

    @GetMapping("/all")
    public ResponseEntity<?> getAllOrders(@RequestHeader("Authorization") String tokenHeader) {
        return authUtil.handleWithAdmin(tokenHeader, () ->
                ResponseEntity.ok(orderService.getAllOrders())
        );
    }

    // 1. 提交购物车生成订单
    @PostMapping("/submit")
    public ResponseEntity<Order> submitOrder(@RequestBody List<CartItemDTO> cartItems) {
        Order createdOrder = orderService.submitCartAsOrder(cartItems);
        return ResponseEntity.ok(createdOrder);
    }

    // 2. 查询用户的所有订单
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    // 3. 查询单个订单详情（含订单项）
    @GetMapping("/{orderId:\\d+}")
    public ResponseEntity<Order> getOrderDetail(@PathVariable Long orderId) {
        Order order = orderService.getOrderById(orderId);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/{orderId}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long orderId, @RequestBody Order updatedOrder) {
        Order order = orderService.updateOrder(orderId, updatedOrder);
        return ResponseEntity.ok(order);
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long orderId) {
        boolean deleted = orderService.deleteOrder(orderId);
        if (deleted) {
            return ResponseEntity.noContent().build();  // 204 无内容，删除成功
        } else {
            return ResponseEntity.notFound().build();   // 404 未找到订单
        }
    }

}
