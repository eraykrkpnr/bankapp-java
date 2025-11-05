package com.kray.bank.services;

import com.kray.bank.dto.TransferRequestDto;

public interface TransactionService {
    void transferMoney(TransferRequestDto request);
}
