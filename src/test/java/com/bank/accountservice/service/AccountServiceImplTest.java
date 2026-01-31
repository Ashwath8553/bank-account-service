package com.bank.accountservice.service;

import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.entity.Transaction;
import com.bank.accountservice.enums.AccountType;
import com.bank.accountservice.enums.TransactionType;
import com.bank.accountservice.exception.InsufficientBalanceException;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    @Test
    void createAccount_withInitialBalance_savesAccountAndTransaction() {
        CreateAccountRequest req = CreateAccountRequest.builder()
                .accountHolderName("Test User")
                .accountType(AccountType.SAVINGS)
                .initialBalance(100.0)
                .build();

        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> {
            Account a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction t = inv.getArgument(0);
            t.setId(1L);
            return t;
        });

        var resp = accountService.createAccount(req);

        assertThat(resp).isNotNull();
        assertThat(resp.getAccountHolderName()).isEqualTo("Test User");
        assertThat(resp.getBalance()).isEqualTo(100.0);
        assertThat(resp.getAccountNumber()).isNotBlank();

        verify(accountRepository, times(1)).save(any(Account.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    void deposit_updatesBalanceAndSavesTransaction() {
        String accNum = "ACCT-123";
        Account existing = Account.builder()
                .id(1L)
                .accountNumber(accNum)
                .accountHolderName("User")
                .balance(200.0)
                .accountType(AccountType.CURRENT)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findByAccountNumber(accNum)).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = accountService.deposit(accNum, 50.0);

        assertThat(resp.getBalance()).isEqualTo(250.0);
        ArgumentCaptor<Transaction> txCap = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCap.capture());
        Transaction tx = txCap.getValue();
        assertThat(tx.getTransactionType()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(tx.getAmount()).isEqualTo(50.0);
    }

    @Test
    void withdraw_success_updatesBalanceAndSavesTransaction() {
        String accNum = "ACCT-456";
        Account existing = Account.builder()
                .id(2L)
                .accountNumber(accNum)
                .accountHolderName("User2")
                .balance(300.0)
                .accountType(AccountType.SAVINGS)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findByAccountNumber(accNum)).thenReturn(Optional.of(existing));
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        var resp = accountService.withdraw(accNum, 100.0);

        assertThat(resp.getBalance()).isEqualTo(200.0);
        ArgumentCaptor<Transaction> txCap = ArgumentCaptor.forClass(Transaction.class);
        verify(transactionRepository).save(txCap.capture());
        Transaction tx = txCap.getValue();
        assertThat(tx.getTransactionType()).isEqualTo(TransactionType.WITHDRAW);
        assertThat(tx.getAmount()).isEqualTo(100.0);
    }

    @Test
    void withdraw_insufficientBalance_throwsException() {
        String accNum = "ACCT-789";
        Account existing = Account.builder()
                .id(3L)
                .accountNumber(accNum)
                .accountHolderName("User3")
                .balance(50.0)
                .accountType(AccountType.CURRENT)
                .createdAt(LocalDateTime.now())
                .build();

        when(accountRepository.findByAccountNumber(accNum)).thenReturn(Optional.of(existing));

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(accNum, 100.0));

        verify(transactionRepository, never()).save(any(Transaction.class));
    }
}
