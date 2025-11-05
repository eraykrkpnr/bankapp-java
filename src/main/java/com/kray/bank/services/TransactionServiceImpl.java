package com.kray.bank.services;

import org.springframework.stereotype.Service;

import com.kray.bank.dto.TransferRequestDto;
import com.kray.bank.entity.Account;
import com.kray.bank.repository.AccountRepository;
import jakarta.transaction.Transactional;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final AccountRepository accountRepository;

    public TransactionServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    @Override
    public void transferMoney(TransferRequestDto request) {
        Account fromAccount = accountRepository.findByIban(request.getFromIban())
                .orElseThrow(() -> new IllegalArgumentException("From account not found"));

        Account toAccount = accountRepository.findByIban(request.getToIban())
                .orElseThrow(() -> new IllegalArgumentException("To account not found"));

        if (fromAccount.getBalance() < request.getAmount()) {
            throw new IllegalArgumentException("Insufficient funds");
        }

        fromAccount.setBalance(fromAccount.getBalance() - request.getAmount());
        toAccount.setBalance(toAccount.getBalance() + request.getAmount());
    }
}
