package com.booknest.order.service;

import com.booknest.order.entity.Address;
import com.booknest.order.entity.Order;
import com.booknest.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    @Test
    void placeOrderBuildsLineItemsAndTotalsAmount() {
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setOrderId(11L);
            return order;
        });
        ReflectionTestUtils.setField(orderService, "bookServiceUrl", "http://book-service");
        ReflectionTestUtils.setField(orderService, "restTemplate", restTemplate);

        Address address = new Address("Kapil", "9999999999", "1A", "MG Road", "Pune", "MH", "411001", "India");
        List<Map<String, Object>> items = List.of(
                Map.of("bookId", 1L, "bookTitle", "Domain-Driven Design", "price", 500.0, "quantity", 2),
                Map.of("bookId", 2L, "bookTitle", "Clean Architecture", "price", 400.0, "quantity", 1)
        );

        Order order = orderService.placeOrder(5L, items, address, "COD");

        assertEquals(5L, order.getUserId());
        assertEquals("PLACED", order.getOrderStatus());
        assertEquals(1400.0, order.getAmountPaid());
        assertEquals(2, order.getItems().size());
    }

    @Test
    void cancelOrderRejectsDifferentUser() {
        Order order = new Order();
        order.setOrderId(11L);
        order.setUserId(5L);
        order.setOrderStatus("PLACED");

        when(orderRepository.findById(11L)).thenReturn(Optional.of(order));

        RuntimeException ex = assertThrows(RuntimeException.class, () -> orderService.cancelOrder(11L, 99L));

        assertTrue(ex.getMessage().contains("Unauthorized"));
        verify(orderRepository, never()).save(any());
    }
}
