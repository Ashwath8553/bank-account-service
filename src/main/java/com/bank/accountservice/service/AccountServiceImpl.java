package com.bank.accountservice.service;

import com.bank.accountservice.dto.AccountResponse;
import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.entity.Transaction;
import com.bank.accountservice.enums.TransactionType;
import com.bank.accountservice.exception.AccountNotFoundException;
import com.bank.accountservice.exception.InsufficientBalanceException;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    @Override
    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        String accountNumber = "ACCT-" + UUID.randomUUID().toString().replaceAll("-", "").substring(0, 12).toUpperCase();

        Account account = Account.builder()
                .accountNumber(accountNumber)
                .accountHolderName(request.getAccountHolderName())
                .balance(request.getInitialBalance() == null ? 0.0 : request.getInitialBalance())
                .accountType(request.getAccountType())
                .createdAt(LocalDateTime.now())
                .build();

        Account saved = accountRepository.save(account);

        // Save initial deposit transaction if > 0
        if (saved.getBalance() != null && saved.getBalance() > 0) {
            Transaction tx = Transaction.builder()
                    .account(saved)
                    .amount(saved.getBalance())
                    .transactionType(TransactionType.DEPOSIT)
                    .transactionTime(LocalDateTime.now())
                    .build();
            transactionRepository.save(tx);
        }

        return mapToResponse(saved);
    }

    @Override
    public AccountResponse getAccountByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
        return mapToResponse(account);
    }

    @Override
    @Transactional
    public AccountResponse deposit(String accountNumber, Double amount) {
        if (amount == null || amount <= 0) throw new IllegalArgumentException("Deposit amount must be greater than zero");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));

        double current = account.getBalance() == null ? 0.0 : account.getBalance();
        account.setBalance(current + amount);
        Account saved = accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .account(saved)
                .amount(amount)
                .transactionType(TransactionType.DEPOSIT)
                .transactionTime(LocalDateTime.now())
                .build();
        transactionRepository.save(tx);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public AccountResponse withdraw(String accountNumber, Double amount) {
        if (amount == null || amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be greater than zero");

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));

        double current = account.getBalance() == null ? 0.0 : account.getBalance();
        if (current - amount < 0) {
            throw new InsufficientBalanceException("Insufficient balance for withdrawal");
        }

        account.setBalance(current - amount);
        Account saved = accountRepository.save(account);

        Transaction tx = Transaction.builder()
                .account(saved)
                .amount(amount)
                .transactionType(TransactionType.WITHDRAW)
                .transactionTime(LocalDateTime.now())
                .build();
        transactionRepository.save(tx);

        return mapToResponse(saved);
    }

    @Override
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<Transaction> getTransactions(String accountNumber) {
        // Ensure account exists
        accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
        return transactionRepository.findByAccount_AccountNumber(accountNumber);
    }

    private AccountResponse mapToResponse(Account account) {
        return AccountResponse.builder()
                .accountNumber(account.getAccountNumber())
                .accountHolderName(account.getAccountHolderName())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .build();
    }
}
