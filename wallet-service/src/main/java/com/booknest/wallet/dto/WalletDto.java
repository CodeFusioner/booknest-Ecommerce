package com.booknest.wallet.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

public class WalletDto {
    @Data
    public static class DepositRequest {
        @NotNull @Positive private Double amount;
        private String remarks = "Wallet top-up";
    }

    @Data
    public static class PayRequest {
        @NotNull @Positive private Double amount;
        @NotNull private Long orderId;
    }
}
