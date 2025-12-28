package org.webback.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.webback.dto.CartItemDTO;
import org.webback.entity.Book;
import org.webback.entity.Order;
import org.webback.entity.OrderItem;
import org.webback.entity.User;
import org.webback.repository.BookRepository;
import org.webback.repository.OrderItemRepository;
import org.webback.repository.OrderRepository;
import org.webback.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookRepository bookRepository;

    // 提交购物车生成订单
    public Order submitCartAsOrder(List<CartItemDTO> cartItems) {
        if (cartItems.isEmpty()) return null;

        Long userId = cartItems.get(0).getUserId();
        User user = userRepository.findById(userId).orElseThrow();

        Order order = new Order();
        order.setUser(user);
        order.setStatus("pending");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        double total = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItemDTO dto : cartItems) {
            Book book = bookRepository.findById(dto.getBookId()).orElseThrow();

            OrderItem item = new OrderItem();
            item.setBook(book);
            item.setQuantity(dto.getQuantity());
            item.setPrice(book.getPrice());
            item.setOrder(order);

            total += book.getPrice() * dto.getQuantity();
            orderItems.add(item);
        }

        order.setTotalAmount(total);
        order.setOrderItems(orderItems);

        return orderRepository.save(order); // 级联保存 OrderItem
    }

    // 查询某用户的所有订单
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // 查询订单详情
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在，ID: " + orderId));
    }



    @Transactional
    public Order updateOrder(Long orderId, Order updatedOrder) {
        Order existingOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        // 如果状态字段不为空，进行状态变更逻辑
        if (updatedOrder.getStatus() != null && !updatedOrder.getStatus().trim().isEmpty()) {
            String newStatus = updatedOrder.getStatus().trim();

            // 如果变更为 paid 且之前不是 paid
            if ("paid".equalsIgnoreCase(newStatus) && !"paid".equalsIgnoreCase(existingOrder.getStatus())) {
                List<String> insufficientBooks = new ArrayList<>();

                for (OrderItem item : existingOrder.getOrderItems()) {
                    Book book = item.getBook();
                    int stock = book.getStock();
                    int quantity = item.getQuantity();

                    if (stock < quantity) {
                        insufficientBooks.add(book.getName());
                    }
                }

                if (!insufficientBooks.isEmpty()) {
                    throw new RuntimeException("以下书籍库存不足：" + String.join("，", insufficientBooks));
                }

                // 库存充足，正式扣减
                for (OrderItem item : existingOrder.getOrderItems()) {
                    Book book = item.getBook();
                    book.setStock(book.getStock() - item.getQuantity());
                    bookRepository.save(book);
                }
            }

            existingOrder.setStatus(newStatus);
        }

        // 地址更新
        if (updatedOrder.getAddress() != null && !updatedOrder.getAddress().trim().isEmpty()) {
            existingOrder.setAddress(updatedOrder.getAddress());
        }

        return orderRepository.save(existingOrder);
    }



    public boolean deleteOrder(Long orderId) {
        Optional<Order> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isPresent()) {
            orderRepository.deleteById(orderId);
            return true;
        }
        return false;
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

}
