package com.example.bankcards.dto;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.TransactionStatus;
import lombok.*;

import java.math.BigDecimal;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private Card fromCardNumber;
    private Card toCardNumber;
    private BigDecimal amount;
    private TransactionStatus status;

}
