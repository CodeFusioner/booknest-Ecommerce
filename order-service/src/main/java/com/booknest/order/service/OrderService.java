package com.booknest.order.service;

import com.booknest.order.dto.OrderDto.*;
import com.booknest.order.entity.Address;
import com.booknest.order.entity.Order;
import com.booknest.order.entity.OrderItem;
import com.booknest.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * =====================================================
 * OrderService - Business logic for Order management
 * =====================================================
 *
 * Supports:
 * 1. Place order with Cash on Delivery (COD)
 * 2. Place order with Razorpay online payment
 * 3. Track order status
 * 4. Admin order management
 * 5. Analytics
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());

    @Value("${notification.service.url:http://localhost:8087}")
    private String notificationServiceUrl;

    @Value("${auth.service.url:http://localhost:8081}")
    private String authServiceUrl;

    @Value("${book.service.url:http://localhost:8082}")
    private String bookServiceUrl;

    @Value("${wallet.service.url:http://localhost:8085}")
    private String walletServiceUrl;

    @Value("${razorpay.key.secret:}")
    private String razorpaySecret;

    /**
     * Place an order (COD or Wallet).
     *
     * @param userId          - customer placing the order
     * @param items           - list of items [{bookId, bookTitle, price, quantity, ...}]
     * @param address         - delivery address
     * @param modeOfPayment   - "COD" or "WALLET"
     * @return saved Order
     */
    public Order placeOrder(PlaceOrderRequest request) {

        // Create the Order entity
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setModeOfPayment(request.getModeOfPayment());
        order.setDeliveryAddress(request.getAddress());

        // For COD → status is PLACED, wallet → status is CONFIRMED (payment done)
        order.setOrderStatus(request.getModeOfPayment().equals("COD") ? "PLACED" : "CONFIRMED");

        // Convert the items list to OrderItem entities
        List<OrderItem> orderItems = new ArrayList<>();
        for (OrderItemRequest itemData : request.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setBookId(itemData.getBookId());
            oi.setBookTitle(itemData.getBookTitle());
            oi.setAuthor(itemData.getAuthor());
            oi.setCoverImageUrl(itemData.getCoverImageUrl());
            oi.setPrice(itemData.getPrice());
            oi.setQuantity(itemData.getQuantity());
            oi.setOrder(order); // Link to the parent order
            orderItems.add(oi);
        }

        order.setItems(orderItems);
        order.recalculateAmount(); // Set total from items

        reserveStock(order);
        if ("WALLET".equals(order.getModeOfPayment())) {
            debitWallet(order);
        }

        Order savedOrder = orderRepository.save(order);
        notifyOrderPlaced(savedOrder);
        notifyAdminsForNewOrder(savedOrder);
        return savedOrder;
    }

    public Order placeOrder(Long userId, List<Map<String, Object>> items,
                            Address address, String modeOfPayment) {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setUserId(userId);
        request.setAddress(address);
        request.setModeOfPayment(modeOfPayment);
        request.setItems(items.stream().map(item -> {
            OrderItemRequest dto = new OrderItemRequest();
            dto.setBookId(((Number) item.get("bookId")).longValue());
            dto.setBookTitle((String) item.get("bookTitle"));
            dto.setAuthor((String) item.getOrDefault("author", ""));
            dto.setCoverImageUrl((String) item.getOrDefault("coverImageUrl", ""));
            dto.setPrice(((Number) item.get("price")).doubleValue());
            dto.setQuantity(((Number) item.get("quantity")).intValue());
            return dto;
        }).toList());
        return placeOrder(request);
    }

    /**
     * Confirm a Razorpay payment and update order.
     *
     * Called after Razorpay payment is verified on the frontend.
     * The frontend sends razorpay_payment_id, razorpay_order_id.
     *
     * @param orderId             - our internal order ID
     * @param razorpayPaymentId   - Razorpay's payment ID
     * @param razorpayOrderId     - Razorpay's order ID
     */
    public Order confirmRazorpayPayment(ConfirmPaymentRequest request) {
        verifyRazorpaySignature(request.getRazorpayOrderId(), request.getRazorpayPaymentId(), request.getRazorpaySignature());
        Order order = getOrderById(request.getOrderId());
        order.setRazorpayPaymentId(request.getRazorpayPaymentId());
        order.setRazorpayOrderId(request.getRazorpayOrderId());
        order.setModeOfPayment("RAZORPAY");
        order.setOrderStatus("CONFIRMED"); // Mark as confirmed after payment
        Order updated = orderRepository.save(order);
        notifyUser(order.getUserId(), "PAYMENT_CONFIRMED",
                "Payment confirmed for Order #" + request.getOrderId() + ". Your books are being prepared.");
        return updated;
    }

    public Order confirmRazorpayPayment(Long orderId, String razorpayPaymentId, String razorpayOrderId) {
        ConfirmPaymentRequest request = new ConfirmPaymentRequest();
        request.setOrderId(orderId);
        request.setRazorpayPaymentId(razorpayPaymentId);
        request.setRazorpayOrderId(razorpayOrderId);
        return confirmRazorpayPayment(request);
    }

    /**
     * Get all orders (Admin view).
     */
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Order> getOrdersPage(Pageable pageable) {
        return orderRepository.findAll(pageable);
    }

    /**
     * Get a specific order by ID.
     */
    @Transactional(readOnly = true)
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with ID: " + orderId));
    }

    /**
     * Get all orders for a specific customer.
     */
    @Transactional(readOnly = true)
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId);
    }

    @Transactional(readOnly = true)
    public Page<Order> getOrdersByUser(Long userId, Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable);
    }

    /**
     * Update order status (Admin only).
     *
     * Valid transitions:
     * PLACED → CONFIRMED → DISPATCHED → DELIVERED
     * Any → CANCELLED
     */
    public Order changeStatus(Long orderId, String newStatus) {
        Order order = getOrderById(orderId);

        // Validate the new status
        List<String> validStatuses = Arrays.asList("PLACED", "CONFIRMED", "DISPATCHED", "DELIVERED", "CANCELLED");
        if (!validStatuses.contains(newStatus)) {
            throw new RuntimeException("Invalid status: " + newStatus + ". Valid: " + validStatuses);
        }

        order.setOrderStatus(newStatus);
        Order updated = orderRepository.save(order);
        notifyUser(order.getUserId(), "ORDER_STATUS",
                "Order #" + orderId + " is now " + newStatus + ".");
        return updated;
    }

    /**
     * Cancel an order (Customer).
     * Can only cancel if status is PLACED or CONFIRMED.
     */
    public Order cancelOrder(Long orderId, Long userId) {
        Order order = getOrderById(orderId);

        // Verify the order belongs to this user
        if (!order.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized: This order does not belong to you.");
        }

        // Can't cancel if already dispatched or delivered
        if (order.getOrderStatus().equals("CANCELLED")) {
            throw new RuntimeException("Order is already cancelled.");
        }
        if (order.getOrderStatus().equals("DISPATCHED") || order.getOrderStatus().equals("DELIVERED")) {
            throw new RuntimeException("Cannot cancel an order that is already " + order.getOrderStatus());
        }

        order.setOrderStatus("CANCELLED");
        restoreStock(order);
        refundIfPrepaid(order);
        Order updated = orderRepository.save(order);
        notifyUser(order.getUserId(), "ORDER_CANCELLED",
                "Order #" + orderId + " has been cancelled.");
        return updated;
    }

    /**
     * Delete an order (Admin only).
     */
    public void deleteOrder(Long orderId) {
        if (!orderRepository.existsById(orderId)) {
            throw new RuntimeException("Order not found: " + orderId);
        }
        orderRepository.deleteById(orderId);
    }

    /**
     * Get platform analytics for admin dashboard.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getAnalytics() {
        Map<String, Object> analytics = new HashMap<>();

        // Total revenue from delivered orders
        analytics.put("totalRevenue", orderRepository.getTotalRevenue());

        // Total number of orders
        analytics.put("totalOrders", orderRepository.count());

        // Orders grouped by status
        Map<String, Long> statusCounts = new HashMap<>();
        orderRepository.countByStatus().forEach(row -> {
            statusCounts.put((String) row[0], (Long) row[1]);
        });
        analytics.put("ordersByStatus", statusCounts);

        // Top 5 selling books
        List<Map<String, Object>> topBooks = new ArrayList<>();
        orderRepository.findTopSellingBooks().stream().limit(5).forEach(row -> {
            Map<String, Object> book = new HashMap<>();
            book.put("bookId", row[0]);
            book.put("title", row[1]);
            book.put("totalSold", row[2]);
            topBooks.add(book);
        });
        analytics.put("topSellingBooks", topBooks);

        List<Map<String, Object>> revenueByDate = new ArrayList<>();
        orderRepository.revenueByDate().forEach(row -> {
            Map<String, Object> item = new HashMap<>();
            item.put("date", row[0].toString());
            item.put("revenue", row[1]);
            revenueByDate.add(item);
        });
        analytics.put("revenueByDate", revenueByDate);

        List<Map<String, Object>> topCustomers = new ArrayList<>();
        orderRepository.findTopCustomers().stream().limit(5).forEach(row -> {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", row[0]);
            item.put("orders", row[1]);
            item.put("spend", row[2]);
            topCustomers.add(item);
        });
        analytics.put("topCustomers", topCustomers);

        return analytics;
    }

    @Transactional(readOnly = true)
    public String generateInvoiceContent(Long orderId) {
        Order order = getOrderById(orderId);

        StringBuilder invoice = new StringBuilder();
        invoice.append("BookNest Invoice").append("\n");
        invoice.append("Invoice No: INV-").append(String.format("%06d", order.getOrderId())).append("\n");
        invoice.append("Order ID: ").append(order.getOrderId()).append("\n");
        invoice.append("Order Date: ").append(order.getOrderDate()).append("\n");
        invoice.append("Payment Mode: ").append(order.getModeOfPayment()).append("\n");
        invoice.append("Order Status: ").append(order.getOrderStatus()).append("\n\n");

        Address address = order.getDeliveryAddress();
        invoice.append("Delivery Address").append("\n");
        invoice.append(address.getRecipientName()).append("\n");
        if (address.getFlatNumber() != null && !address.getFlatNumber().isBlank()) {
            invoice.append(address.getFlatNumber()).append(", ");
        }
        invoice.append(address.getStreetAddress()).append("\n");
        invoice.append(address.getCity()).append(", ").append(address.getState()).append(" - ").append(address.getPincode()).append("\n");
        invoice.append(address.getCountry()).append("\n");
        invoice.append("Mobile: ").append(address.getMobileNumber()).append("\n\n");

        invoice.append("Items").append("\n");
        for (OrderItem item : order.getItems()) {
            invoice.append("- ")
                    .append(item.getBookTitle())
                    .append(" | Qty: ")
                    .append(item.getQuantity())
                    .append(" | Price: ₹")
                    .append(String.format("%.2f", item.getPrice()))
                    .append(" | Total: ₹")
                    .append(String.format("%.2f", item.getPrice() * item.getQuantity()))
                    .append("\n");
        }

        invoice.append("\nGrand Total: ₹").append(String.format("%.2f", order.getAmountPaid())).append("\n");
        invoice.append("Thank you for shopping with BookNest.");
        return invoice.toString();
    }

    @Transactional(readOnly = true)
    public byte[] generateInvoicePdf(Long orderId) {
        String escaped = generateInvoiceContent(orderId)
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replace("\r", "")
                .replace("\n", ") Tj T* (");
        String stream = "BT /F1 10 Tf 50 780 Td (" + escaped + ") Tj ET";
        String pdf = "%PDF-1.4\n"
                + "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n"
                + "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n"
                + "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n"
                + "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n"
                + "5 0 obj << /Length " + stream.length() + " >> stream\n" + stream + "\nendstream endobj\n"
                + "xref\n0 6\n0000000000 65535 f \n"
                + "trailer << /Root 1 0 R /Size 6 >>\nstartxref\n0\n%%EOF";
        return pdf.getBytes(StandardCharsets.UTF_8);
    }

    private void reserveStock(Order order) {
        for (OrderItem item : order.getItems()) {
            updateStock(item.getBookId(), -item.getQuantity());
        }
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getItems()) {
            updateStock(item.getBookId(), item.getQuantity());
        }
    }

    private void updateStock(Long bookId, int quantity) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-User-Role", "ADMIN");
        restTemplate.exchange(
                bookServiceUrl + "/api/books/" + bookId + "/stock",
                HttpMethod.PATCH,
                new HttpEntity<>(Map.of("quantity", quantity), headers),
                Object.class
        );
    }

    private void debitWallet(Order order) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-User-Id", String.valueOf(order.getUserId()));
        headers.add("X-User-Role", "CUSTOMER");
        restTemplate.postForObject(
                walletServiceUrl + "/api/wallet/" + order.getUserId() + "/pay",
                new HttpEntity<>(Map.of("amount", order.getAmountPaid(), "orderId", 0L), headers),
                Object.class
        );
    }

    private void refundIfPrepaid(Order order) {
        if ("WALLET".equals(order.getModeOfPayment()) || "RAZORPAY".equals(order.getModeOfPayment())) {
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.add("X-User-Id", String.valueOf(order.getUserId()));
                headers.add("X-User-Role", "CUSTOMER");
                restTemplate.postForObject(
                        walletServiceUrl + "/api/wallet/" + order.getUserId() + "/deposit",
                        new HttpEntity<>(Map.of("amount", order.getAmountPaid(), "remarks", "Refund for cancelled Order #" + order.getOrderId()), headers),
                        Object.class
                );
            } catch (Exception ignored) {
            }
        }
    }

    private void verifyRazorpaySignature(String razorpayOrderId, String razorpayPaymentId, String signature) {
        if (razorpaySecret == null || razorpaySecret.isBlank()) return;
        if (razorpayOrderId == null || razorpayOrderId.isBlank()
                || signature == null || signature.isBlank()) {
            throw new RuntimeException("Razorpay signature is required for payment verification.");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpaySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] digest = mac.doFinal((razorpayOrderId + "|" + razorpayPaymentId).getBytes(StandardCharsets.UTF_8));
            StringBuilder expected = new StringBuilder();
            for (byte b : digest) expected.append(String.format("%02x", b));
            if (!expected.toString().equals(signature)) {
                throw new RuntimeException("Invalid Razorpay payment signature.");
            }
        } catch (RuntimeException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new RuntimeException("Could not verify Razorpay signature.");
        }
    }

    private void notifyOrderPlaced(Order order) {
        notifyUser(order.getUserId(), "ORDER_PLACED",
                "Order #" + order.getOrderId() + " has been placed successfully.");
        Map<String, Object> user = fetchUser(order.getUserId());
        if (user != null && user.get("email") != null) {
            sendEmail((String) user.get("email"),
                    "BookNest Order Confirmation",
                    "Hi " + user.getOrDefault("fullName", "Reader") + ", your order #" + order.getOrderId()
                            + " has been placed successfully for ₹" + String.format("%.2f", order.getAmountPaid()) + ".");
        }
    }

    @SuppressWarnings("unchecked")
    private void notifyAdminsForNewOrder(Order order) {
        try {
            List<Map<String, Object>> users = restTemplate.getForObject(
                    authServiceUrl + "/api/auth/users",
                    List.class
            );
            if (users == null) return;

            for (Map<String, Object> user : users) {
                if ("ADMIN".equals(user.get("role"))) {
                    Number adminId = (Number) user.get("userId");
                    if (adminId != null) {
                        notifyUser(adminId.longValue(), "ADMIN_NEW_ORDER",
                                "New order #" + order.getOrderId() + " placed for ₹" + String.format("%.2f", order.getAmountPaid()) + ".");
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchUser(Long userId) {
        try {
            return restTemplate.getForObject(authServiceUrl + "/api/auth/user/" + userId, Map.class);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void notifyUser(Long userId, String type, String message) {
        try {
            restTemplate.postForObject(
                    notificationServiceUrl + "/api/notifications/send",
                    Map.of("userId", userId, "type", type, "message", message),
                    Object.class
            );
        } catch (Exception ignored) {
        }
    }

    private void sendEmail(String toEmail, String subject, String body) {
        try {
            restTemplate.postForObject(
                    notificationServiceUrl + "/api/notifications/email",
                    Map.of("toEmail", toEmail, "subject", subject, "body", body),
                    Object.class
            );
        } catch (Exception ignored) {
        }
    }
}
