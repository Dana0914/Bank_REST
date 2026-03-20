package com.example.bankcards.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import com.example.bankcards.dto.TransactionRequest;
import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.*;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.BadRequestException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.TransactionMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;


class TransactionServiceTest {

    @InjectMocks
    private TransactionService transactionService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private TransactionMapper transactionMapper;

    @Mock
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void transferBetweenCards_success() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        currentUser.setRole(Role.USER);
        currentUser.setUsername("johndoe");
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User userEntity = new User();
        userEntity.setId(currentUser.getId());

        Card fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setUser(userEntity);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(20L);
        toCard.setUser(userEntity);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));


        Transaction savedTx = new Transaction();
        savedTx.setId(100L);
        savedTx.setFromCard(fromCard);
        savedTx.setToCard(toCard);
        savedTx.setAmount(BigDecimal.valueOf(100));
        savedTx.setStatus(TransactionStatus.COMPLETED);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTx);

        TransactionResponse txResponse = new TransactionResponse();
        txResponse.setId(100L);
        when(transactionMapper.toResponse(savedTx)).thenReturn(txResponse);

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(100));

        TransactionResponse result = transactionService.transferBetweenCards(request);

        assertNotNull(result);
        assertEquals(100L, result.getId());
        assertEquals(BigDecimal.valueOf(400), fromCard.getBalance()); // списано
        assertEquals(BigDecimal.valueOf(300), toCard.getBalance());   // зачислено
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transferBetweenCards_fromCardNotFound_throwsNotFoundException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        when(cardRepository.findById(10L)).thenReturn(Optional.empty());

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(100));

        assertThrows(NotFoundException.class,
                () -> transactionService.transferBetweenCards(request));
    }

    @Test
    void transferBetweenCards_toCardNotFound_throwsNotFoundException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User userEntity = new User();
        userEntity.setId(1L);

        Card fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setUser(userEntity);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.empty());

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(100));

        assertThrows(NotFoundException.class,
                () -> transactionService.transferBetweenCards(request));
    }

    @Test
    void transferBetweenCards_accessDenied_throwsAccessDeniedException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User cardOwner = new User();
        cardOwner.setId(2L);

        Card fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setUser(cardOwner);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(20L);
        toCard.setUser(cardOwner);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(100));

        assertThrows(AccessDeniedException.class,
                () -> transactionService.transferBetweenCards(request));
    }

    @Test
    void transferBetweenCards_insufficientBalance_throwsBadRequestException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User userEntity = new User();
        userEntity.setId(1L);

        Card fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setUser(userEntity);
        fromCard.setBalance(BigDecimal.valueOf(50)); // мало средств
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(20L);
        toCard.setUser(userEntity);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(100));

        assertThrows(BadRequestException.class,
                () -> transactionService.transferBetweenCards(request));
    }

    @Test
    void transferBetweenCards_invalidAmount_throwsBadRequestException() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User userEntity = new User();
        userEntity.setId(1L);

        Card fromCard = new Card();
        fromCard.setId(10L);
        fromCard.setUser(userEntity);
        fromCard.setBalance(BigDecimal.valueOf(500));
        fromCard.setStatus(CardStatus.ACTIVE);

        Card toCard = new Card();
        toCard.setId(20L);
        toCard.setUser(userEntity);
        toCard.setBalance(BigDecimal.valueOf(200));
        toCard.setStatus(CardStatus.ACTIVE);

        when(cardRepository.findById(10L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(20L)).thenReturn(Optional.of(toCard));

        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(10L);
        request.setToCardId(20L);
        request.setAmount(BigDecimal.valueOf(-10));

        assertThrows(BadRequestException.class,
                () -> transactionService.transferBetweenCards(request));
    }
}
