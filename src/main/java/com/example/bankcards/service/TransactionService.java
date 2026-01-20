package com.example.bankcards.service;


import com.example.bankcards.dto.TransactionRequest;
import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.TransactionStatus;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.TransactionMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransactionService {
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);
    private TransactionRepository transactionRepository;
    private CardRepository cardRepository;
    private TransactionMapper transactionMapper;
    private AuthService authService;

    public TransactionService(TransactionRepository transactionRepository,
                              CardRepository cardRepository,
                              TransactionMapper transactionMapper,
                              AuthService authService) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
        this.transactionMapper = transactionMapper;
        this.authService = authService;
    }

    @Transactional
    public TransactionResponse transferBetweenCards(
            TransactionRequest request
    ) {
        logger.info(
                "Starting transfer from card {} to card {} for amount {}",
                request.getFromCardId(),
                request.getToCardId(),
                request.getAmount()
        );

        Long currentUserId = authService.getCurrentUser().getId();

        Card fromCard = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> {
                    logger.warn("From card not found: {}", request.getFromCardId());
                    return new NotFoundException("From card not found");
                });

        Card toCard = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> {
                    logger.warn("To card not found: {}", request.getToCardId());
                    return new NotFoundException("To card not found");
                });

        if (!fromCard.getUser().getId().equals(currentUserId)) {
            logger.warn("User {} is not owner of card {}", currentUserId, fromCard.getId());
            throw new AccessDeniedException("Access denied");
        }

        if (fromCard.getStatus() != CardStatus.ACTIVE || toCard.getStatus() != CardStatus.ACTIVE) {
            logger.warn("Inactive card detected: from={}, to={}", fromCard.getStatus(), toCard.getStatus());
            throw new BadRequestException("Card is not active");
        }

        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("Invalid transfer amount {}", request.getAmount());
            throw new BadRequestException("Invalid amount");
        }

        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            logger.warn("Insufficient balance on card {} (balance={}, amount={})",
                    fromCard.getId(),
                    fromCard.getBalance(),
                    request.getAmount()
            );
            throw new BadRequestException("Insufficient balance");
        }

        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));

        Transaction tx = new Transaction();
        tx.setFromCard(fromCard);
        tx.setToCard(toCard);
        tx.setAmount(request.getAmount());
        tx.setStatus(TransactionStatus.COMPLETED);

        Transaction savedTx = transactionRepository.save(tx);

        logger.info("Transaction {} completed successfully", savedTx.getId());
        return transactionMapper.toResponse(savedTx);
    }


    public Page<TransactionResponse> getUserTransactions(Pageable pageable) {
        Long currentUserId = authService.getCurrentUser().getId();
        return transactionRepository
                .findByFromCardUserIdOrToCardUserId(currentUserId, currentUserId, pageable)
                .map(transactionMapper::toResponse);
    }

    public Page<TransactionResponse> getTransactionsByStatus(
            TransactionStatus status,
            Pageable pageable
    ) {
        return transactionRepository.findByStatus(status, pageable)
                .map(transactionMapper::toResponse);
    }






}
