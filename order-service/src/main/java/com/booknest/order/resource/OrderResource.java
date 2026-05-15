package com.booknest.order.resource;

import com.booknest.order.dto.OrderDto.*;
import com.booknest.order.entity.Order;
import com.booknest.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * =====================================================
 * OrderResource - REST API for Orders
 * =====================================================
 *
 * POST   /api/orders/place          → Place order (COD/Wallet)
 * POST   /api/orders/confirm-payment → Confirm Razorpay payment
 * GET    /api/orders/all             → All orders (Admin)
 * GET    /api/orders/{orderId}       → Single order
 * GET    /api/orders/user/{userId}   → Customer's orders
 * PUT    /api/orders/{orderId}/status → Update status (Admin)
 * PUT    /api/orders/{orderId}/cancel → Cancel order (Customer)
 * DELETE /api/orders/{orderId}       → Delete order (Admin)
 * GET    /api/orders/analytics       → Dashboard analytics (Admin)
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderResource {

    private final OrderService orderService;

    /**
     * Place a new order.
     *
     * Request body:
     * {
     *   "userId": 1,
     *   "modeOfPayment": "COD",
     *   "items": [
     *     {"bookId":1, "bookTitle":"...", "price":299.99, "quantity":2, "coverImageUrl":"...", "author":"..."}
     *   ],
     *   "address": {
     *     "recipientName":"John", "mobileNumber":"9999999999",
     *     "flatNumber":"101", "streetAddress":"MG Road",
     *     "city":"Mumbai", "state":"Maharashtra", "pincode":"400001"
     *   }
     * }
     */
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(@RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                            @RequestHeader(value = "X-User-Role", required = false) String role,
                                            @Valid @RequestBody PlaceOrderRequest body) {
        assertOwnerOrAdmin(body.getUserId(), requesterId, role);
        Order order = orderService.placeOrder(body);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    /**
     * Confirm Razorpay payment after frontend verification.
     * Body: {"orderId":1, "razorpayPaymentId":"pay_xxx", "razorpayOrderId":"order_xxx"}
     */
    @PostMapping("/confirm-payment")
    public ResponseEntity<Order> confirmPayment(@RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                @RequestHeader(value = "X-User-Role", required = false) String role,
                                                @Valid @RequestBody ConfirmPaymentRequest body) {
        Order existing = orderService.getOrderById(body.getOrderId());
        assertOwnerOrAdmin(existing.getUserId(), requesterId, role);
        return ResponseEntity.ok(orderService.confirmRazorpayPayment(body));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/page")
    public ResponseEntity<Page<Order>> getOrdersPage(@RequestHeader(value = "X-User-Role", required = false) String role,
                                                     Pageable pageable) {
        assertAdmin(role);
        return ResponseEntity.ok(orderService.getOrdersPage(pageable));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId,
                                              @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                              @RequestHeader(value = "X-User-Role", required = false) String role) {
        Order order = orderService.getOrderById(orderId);
        assertOwnerOrAdmin(order.getUserId(), requesterId, role);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId,
                                                       @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                       @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(orderService.getOrdersByUser(userId));
    }

    @GetMapping("/user/{userId}/page")
    public ResponseEntity<Page<Order>> getOrdersByUserPage(@PathVariable Long userId,
                                                           @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                           @RequestHeader(value = "X-User-Role", required = false) String role,
                                                           Pageable pageable) {
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(orderService.getOrdersByUser(userId, pageable));
    }

    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> changeStatus(@PathVariable Long orderId,
                                              @RequestHeader(value = "X-User-Role", required = false) String role,
                                              @Valid @RequestBody ChangeStatusRequest body) {
        assertAdmin(role);
        return ResponseEntity.ok(orderService.changeStatus(orderId, body.getStatus()));
    }

    @PutMapping("/{orderId}/cancel")
    public ResponseEntity<Order> cancelOrder(@PathVariable Long orderId,
                                             @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                             @RequestHeader(value = "X-User-Role", required = false) String role,
                                             @Valid @RequestBody CancelOrderRequest body) {
        Long userId = body.getUserId();
        assertOwnerOrAdmin(userId, requesterId, role);
        return ResponseEntity.ok(orderService.cancelOrder(orderId, userId));
    }

    @DeleteMapping("/{orderId}")
    public ResponseEntity<Map<String, String>> deleteOrder(@PathVariable Long orderId,
                                                           @RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok(Map.of("message", "Order deleted"));
    }

    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getAnalytics(@RequestHeader(value = "X-User-Role", required = false) String role) {
        assertAdmin(role);
        return ResponseEntity.ok(orderService.getAnalytics());
    }

    @GetMapping("/{orderId}/invoice")
    public ResponseEntity<byte[]> downloadInvoice(@PathVariable Long orderId,
                                                  @RequestHeader(value = "X-User-Id", required = false) String requesterId,
                                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        Order order = orderService.getOrderById(orderId);
        assertOwnerOrAdmin(order.getUserId(), requesterId, role);
        byte[] content = orderService.generateInvoicePdf(orderId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=booknest-invoice-" + orderId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(content);
    }

    private void assertOwnerOrAdmin(Long userId, String requesterId, String role) {
        if ("ADMIN".equals(role)) return;
        if (requesterId == null || !requesterId.equals(String.valueOf(userId))) {
            throw new RuntimeException("Forbidden: requested user does not match authenticated user.");
        }
    }

    private void assertAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("Forbidden: admin role is required.");
        }
    }
}
