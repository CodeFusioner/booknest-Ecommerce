package com.booknest.order.repository;

import com.booknest.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /** All orders for a specific customer */
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    Page<Order> findByUserId(Long userId, Pageable pageable);

    /** All orders with a specific status (e.g., "PLACED") */
    List<Order> findByOrderStatus(String orderStatus);

    /** Orders placed between two dates (for analytics) */
    List<Order> findByOrderDateBetween(LocalDateTime from, LocalDateTime to);

    /** Total revenue query */
    @Query("SELECT COALESCE(SUM(o.amountPaid), 0) FROM Order o WHERE o.orderStatus = 'DELIVERED'")
    Double getTotalRevenue();

    /** Count orders by status */
    @Query("SELECT o.orderStatus, COUNT(o) FROM Order o GROUP BY o.orderStatus")
    List<Object[]> countByStatus();

    /** Top selling books (for analytics) — uses full entity class name */
    @Query("SELECT oi.bookId, oi.bookTitle, SUM(oi.quantity) as totalSold " +
           "FROM com.booknest.order.entity.OrderItem oi " +
           "GROUP BY oi.bookId, oi.bookTitle ORDER BY totalSold DESC")
    List<Object[]> findTopSellingBooks();

    @Query("SELECT DATE(o.orderDate), COALESCE(SUM(o.amountPaid), 0) FROM Order o WHERE o.orderStatus = 'DELIVERED' GROUP BY DATE(o.orderDate) ORDER BY DATE(o.orderDate)")
    List<Object[]> revenueByDate();

    @Query("SELECT o.userId, COUNT(o), COALESCE(SUM(o.amountPaid), 0) FROM Order o GROUP BY o.userId ORDER BY SUM(o.amountPaid) DESC")
    List<Object[]> findTopCustomers();
}
