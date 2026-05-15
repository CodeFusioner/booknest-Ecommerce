package com.booknest.wallet.service;

import com.booknest.wallet.entity.Statement;
import com.booknest.wallet.entity.Wallet;
import com.booknest.wallet.repository.StatementRepository;
import com.booknest.wallet.repository.WalletRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private StatementRepository statementRepository;

    @InjectMocks
    private WalletService walletService;

    @Test
    void addMoneyIncreasesBalanceAndWritesStatement() {
        Wallet wallet = new Wallet();
        wallet.setUserId(7L);
        wallet.setCurrentBalance(100.0);

        when(walletRepository.findByUserId(7L)).thenReturn(Optional.of(wallet));
        when(walletRepository.save(any(Wallet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Wallet updated = walletService.addMoney(7L, 250.0, "Top-up");

        assertEquals(350.0, updated.getCurrentBalance());
        ArgumentCaptor<Statement> statementCaptor = ArgumentCaptor.forClass(Statement.class);
        verify(statementRepository).save(statementCaptor.capture());
        assertEquals("DEPOSIT", statementCaptor.getValue().getTransactionType());
        assertEquals(250.0, statementCaptor.getValue().getAmount());
    }

    @Test
    void payMoneyRejectsInsufficientBalance() {
        Wallet wallet = new Wallet();
        wallet.setUserId(7L);
        wallet.setCurrentBalance(50.0);

        when(walletRepository.findByUserId(7L)).thenReturn(Optional.of(wallet));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> walletService.payMoney(7L, 75.0, 101L));

        assertTrue(ex.getMessage().contains("Insufficient wallet balance"));
        verify(statementRepository, never()).save(any());
    }
}
