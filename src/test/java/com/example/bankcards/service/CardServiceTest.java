package com.example.bankcards.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.dto.SignUpResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.AccessDeniedException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.mapper.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.dao.EmptyResultDataAccessException;


class CardServiceTest {

    @InjectMocks
    private CardService cardService;

    @Mock
    private AuthService authService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private CardMapper cardMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createCard_success() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        currentUser.setRole(Role.USER);
        currentUser.setUsername("johndoe");
        when(authService.getCurrentUser()).thenReturn(currentUser);

        User user = new User();
        user.setId(currentUser.getId());
        when(userRepository.findById(currentUser.getId())).thenReturn(Optional.of(user));

        Card savedCard = new Card();
        savedCard.setId(100L);
        savedCard.setUser(user);
        savedCard.setEncryptedCardNumber("encrypted123");
        savedCard.setBalance(BigDecimal.ZERO);
        savedCard.setStatus(CardStatus.ACTIVE);
        savedCard.setExpiryDate(LocalDate.now().plusYears(3));
        when(cardRepository.save(any(Card.class))).thenReturn(savedCard);

        CardResponse response = new CardResponse();
        response.setId(100L);
        when(cardMapper.toCardResponse(savedCard)).thenReturn(response);

        CardResponse result = cardService.createCard();

        assertNotNull(result);
        assertEquals(100L, result.getId());
        verify(cardRepository, times(1)).save(any(Card.class));
    }


    @Test
    void createCard_userNotFound_throwsNotFoundException() {
        User user = new User();
        user.setId(1L);
        when(authService.getCurrentUser()).thenReturn(new SignUpResponse());
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> cardService.createCard());
    }

    @Test
    void findCardById_success() {
        Card card = new Card();
        card.setId(1L);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        CardResponse response = new CardResponse();
        when(cardMapper.toCardResponse(card)).thenReturn(response);

        CardResponse result = cardService.findCardById(1L);
        assertNotNull(result);
        verify(cardRepository).findById(1L);
    }

    @Test
    void findCardById_notFound_throwsNotFoundException() {
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> cardService.findCardById(1L));
    }

    @Test
    void deleteCard_success() {
        doNothing().when(cardRepository).deleteById(1L);
        assertDoesNotThrow(() -> cardService.deleteCard(1L));
        verify(cardRepository).deleteById(1L);
    }

    @Test
    void deleteCard_notFound_throwsNotFoundException() {
        doThrow(new EmptyResultDataAccessException(1)).when(cardRepository).deleteById(1L);
        assertThrows(NotFoundException.class, () -> cardService.deleteCard(1L));
    }

    @Test
    void changeCardStatus_success() {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);

        Card result = cardService.changeCardStatus(1L, CardStatus.BLOCKED);
        assertEquals(CardStatus.BLOCKED, result.getStatus());
        verify(cardRepository).save(card);
    }

    @Test
    void getCardOrThrow_expiredCard_updatesStatus() {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.ACTIVE);
        card.setExpiryDate(LocalDate.now().minusDays(1));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        Card result = cardService.getCardOrThrow(1L);
        assertEquals(CardStatus.EXPIRED, result.getStatus());
    }

    @Test
    void requestCardBlock_notOwner_throwsAccessDenied() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        currentUser.setRole(Role.USER);
        currentUser.setUsername("johndoe");

        User cardOwner = new User();
        cardOwner.setId(2L);
        Card card = new Card();
        card.setId(1L);
        card.setUser(cardOwner);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        assertThrows(AccessDeniedException.class, () -> cardService.requestCardBlock(1L));
    }

    @Test
    void getBalance_success() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        currentUser.setRole(Role.USER);
        currentUser.setUsername("johndoe");

        User cardOwner = new User();
        cardOwner.setId(1L);
        Card card = new Card();
        card.setId(1L);
        card.setBalance(BigDecimal.valueOf(100));
        card.setUser(cardOwner);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));

        BigDecimal balance = cardService.getBalance(1L);
        assertEquals(BigDecimal.valueOf(100), balance);
    }

    @Test
    void getBalance_accessDenied() {
        SignUpResponse currentUser = new SignUpResponse();
        currentUser.setId(1L);
        currentUser.setRole(Role.USER);
        currentUser.setUsername("johndoe");

        User cardOwner = new User();
        cardOwner.setId(2L);
        Card card = new Card();
        card.setId(1L);
        card.setBalance(BigDecimal.valueOf(100));
        card.setUser(cardOwner);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));


        assertThrows(AccessDeniedException.class, () -> cardService.getBalance(1L));
    }
}

