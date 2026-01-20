package com.example.bankcards.mapper;


import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.entity.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapper {
    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getFromCard(),
                transaction.getToCard(),
                transaction.getAmount(),
                transaction.getStatus()
        );
    }
}
