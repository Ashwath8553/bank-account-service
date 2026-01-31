package com.bank.accountservice.service;

import com.bank.accountservice.dto.AccountResponse;
import com.bank.accountservice.dto.CreateAccountRequest;
import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.entity.Transaction;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(CreateAccountRequest request);

    AccountResponse getAccountByAccountNumber(String accountNumber);

    AccountResponse deposit(String accountNumber, Double amount);

    AccountResponse withdraw(String accountNumber, Double amount);

    List<AccountResponse> getAllAccounts();

    List<Transaction> getTransactions(String accountNumber);
}
