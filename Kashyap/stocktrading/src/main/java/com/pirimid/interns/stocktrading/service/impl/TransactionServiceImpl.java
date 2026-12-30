package com.pirimid.interns.stocktrading.service.impl;

import com.pirimid.interns.stocktrading.DTO.user.UserDTO;
import com.pirimid.interns.stocktrading.model.Transaction;
import com.pirimid.interns.stocktrading.model.User;
import com.pirimid.interns.stocktrading.repository.TransactionRepository;
import com.pirimid.interns.stocktrading.service.TransactionService;
import com.pirimid.interns.stocktrading.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {
    private final TransactionRepository transactionRepository;

    @Override
    public List<UserDTO.TransactionSummaryDTO> getTransactions(UUID userId) {
        return transactionRepository
                .findByUser_UserId(userId)
                .stream()
                .map(UserDTO.TransactionSummaryDTO::from)
                .toList();
    }

    @Override
    @Transactional
    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
}
