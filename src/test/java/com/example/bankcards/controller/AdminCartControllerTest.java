package com.example.bankcards.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
class AdminCardControllerTest {

    @Mock
    private CardService cardService;

    @InjectMocks
    private AdminCardController adminCardController;

    private MockMvc mockMvc;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(adminCardController).build();
    }

    @Test
    void createCard_success() throws Exception {
        CardResponse response = new CardResponse();
        response.setId(1L);
        response.setCardNumber("encrypted123");
        response.setBalance(BigDecimal.ZERO);

        when(cardService.createCard()).thenReturn(response);

        mockMvc.perform(post("/api/admin/cards")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cardNumber").value("encrypted123"))
                .andExpect(jsonPath("$.balance").value(0));

        verify(cardService).createCard();
    }

    @Test
    void getCardById_success() throws Exception {
        CardResponse response = new CardResponse();
        response.setId(1L);
        response.setCardNumber("encrypted123");

        when(cardService.findCardById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/admin/cards/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.cardNumber").value("encrypted123"));

        verify(cardService).findCardById(1L);
    }

    @Test
    void deleteCardById_success() throws Exception {
        doNothing().when(cardService).deleteCard(1L);

        mockMvc.perform(delete("/api/admin/cards/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());

        verify(cardService).deleteCard(1L);
    }

    @Test
    void changeCardStatus_success() throws Exception {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.BLOCKED);
        card.setBalance(BigDecimal.valueOf(100));
        card.setEncryptedCardNumber("encrypted123");
        card.setExpiryDate(LocalDate.now().plusYears(3));

        when(cardService.changeCardStatus(1L, CardStatus.BLOCKED)).thenReturn(card);

        mockMvc.perform(patch("/api/admin/cards/1/status")
                        .param("cardStatus", "BLOCKED")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("BLOCKED"));

        verify(cardService).changeCardStatus(1L, CardStatus.BLOCKED);
    }
}

