package com.booknest.order.dto;

import com.booknest.order.entity.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

public class OrderDto {
    @Data
    public static class PlaceOrderRequest {
        @NotNull private Long userId;
        @NotEmpty private List<OrderItemRequest> items;
        @Valid @NotNull private Address address;
        @NotNull private String modeOfPayment;
    }

    @Data
    public static class OrderItemRequest {
        @NotNull private Long bookId;
        @NotNull private String bookTitle;
        private String author = "";
        private String coverImageUrl = "";
        @NotNull private Double price;
        @NotNull private Integer quantity;
    }

    @Data
    public static class ConfirmPaymentRequest {
        @NotNull private Long orderId;
        @NotNull private String razorpayPaymentId;
        private String razorpayOrderId = "";
        private String razorpaySignature = "";
    }

    @Data
    public static class ChangeStatusRequest {
        @NotNull private String status;
    }

    @Data
    public static class CancelOrderRequest {
        @NotNull private Long userId;
    }
}
