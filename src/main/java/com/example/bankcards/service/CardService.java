package com.example.bankcards.service;


import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardCryptoUtil;
import com.example.bankcards.util.CardExpiryUtil;
import com.example.bankcards.util.CardNumberGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;


@Service
public class CardService {
    private static final Logger logger = LoggerFactory.getLogger(CardService.class);
    private CardRepository cardRepository;
    private UserRepository userRepository;
    private CardMapper cardMapper;
    private AuthService authService;

    public CardService(CardRepository cardRepository,
                       UserRepository userRepository,
                       CardMapper cardMapper, AuthService authService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.cardMapper = cardMapper;
        this.authService = authService;
    }


    @Transactional
    public CardResponse createCard() {
        Long currentUserId = authService.getCurrentUser().getId();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> {
                    logger.warn("User not found for id {}", currentUserId);
                    return new NotFoundException("User not found");
                });

        String plainCardNumber = CardNumberGenerator.generateCardNumber();
        String encryptedCardNumber = CardCryptoUtil.encrypt(plainCardNumber);


        Card card = new Card();
        card.setUser(user);
        card.setEncryptedCardNumber(encryptedCardNumber);
        card.setStatus(CardStatus.ACTIVE);
        card.setBalance(BigDecimal.ZERO);
        card.setExpiryDate(CardExpiryUtil.defaultExpiryDate());

        Card savedCard = cardRepository.save(card);
        logger.info("Card {} created for user {}", savedCard.getId(), currentUserId);
        return cardMapper.toCardResponse(savedCard);
    }




    public Page<CardResponse> findCards(Pageable pageable) {
        return cardRepository.findAll(pageable).map(cardMapper::toCardResponse);
    }

    public CardResponse findCardById(Long cardId) {
        return cardRepository.findById(cardId).map(cardMapper::toCardResponse).orElseThrow(() -> {
            logger.warn("Card not found for id {}", cardId);
            return new NotFoundException("Card not found");
        });
    }

    @Transactional
    public void deleteCard(Long cardId) {
        try {
            cardRepository.deleteById(cardId);
        } catch (EmptyResultDataAccessException e) {
            logger.warn("Attempt to delete non-existing card with id {}", cardId);
            throw new NotFoundException("Card not found");
        }
    }


    @Transactional
    public Card changeCardStatus(Long cardId, CardStatus status) {
        Card card = cardRepository.findById(cardId).orElseThrow(() -> {
            logger.warn("Card not found for id {}", cardId);
            return new NotFoundException("Card not found");
        });

        card.setStatus(status);
        logger.info("Card status changed to {}", status);
        return cardRepository.save(card);
    }

    @Transactional
    public Card getCardOrThrow(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));
        updateStatusIfExpired(card);
        return card;
    }

    private void updateStatusIfExpired(Card card) {
        if (card.getStatus() != CardStatus.EXPIRED &&
                card.getExpiryDate().isBefore(LocalDate.now())) {

            card.setStatus(CardStatus.EXPIRED);
            logger.info("Card {} marked as EXPIRED", card.getId());
        }
    }

    public Page<CardResponse> getUserCards(Pageable pageable) {
        Long currentUserId = authService.getCurrentUser().getId();
        return cardRepository.findByUserId(currentUserId, pageable).map(cardMapper::toCardResponse);
    }

    @Transactional
    public Card requestCardBlock(Long cardId) {
        Long currentUserId = authService.getCurrentUser().getId();

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> {
                    logger.warn("Card not found for id {}", cardId);
                    return new NotFoundException("Card not found");
                });

        if (!card.getUser().getId().equals(currentUserId)) {
            logger.warn("User {} is not owner of card {}", currentUserId, cardId);
            throw new AccessDeniedException("Access denied");
        }

        if (card.getStatus() == CardStatus.BLOCKED) {
            logger.warn("Card {} is already BLOCKED", cardId);
            return card;
        }

        card.setStatus(CardStatus.BLOCKED);
        logger.info("Card {} blocked by user {}", cardId, currentUserId);

        return cardRepository.save(card);
    }


    public BigDecimal getBalance(Long cardId) {
        Long currentUserId = authService.getCurrentUser().getId();
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new NotFoundException("Card not found"));

        if (!card.getUser().getId().equals(currentUserId)) {
            throw new AccessDeniedException("Access denied");
        }

        return card.getBalance();
    }
















}
