package com.pirimid.interns.stocktrading.service;

import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.model.Transaction;

import java.util.List;
import java.util.UUID;

public interface TransactionService {
    List<UserDTO.TransactionSummaryDTO> getTransactions(UUID userId);

    Transaction createTransaction(Transaction transaction);
}
