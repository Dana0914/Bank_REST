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
class UserCardControllerTest {

    @Mock
    private CardService cardService;

    @InjectMocks
    private UserCardController userCardController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userCardController).build();
    }

    @Test
    void blockCard_success() throws Exception {
        Card card = new Card();
        card.setId(1L);
        card.setStatus(CardStatus.BLOCKED);
        card.setEncryptedCardNumber("encrypted123");
        card.setBalance(BigDecimal.valueOf(100));
        card.setExpiryDate(LocalDate.now().plusYears(3));

        when(cardService.requestCardBlock(1L)).thenReturn(card);

        mockMvc.perform(post("/api/cards/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("BLOCKED"))
                .andExpect(jsonPath("$.encryptedCardNumber").value("encrypted123"))
                .andExpect(jsonPath("$.balance").value(100));

        verify(cardService).requestCardBlock(1L);
    }

    @Test
    void getBalance_success() throws Exception {
        Card card = new Card();
        card.setId(1L);
        card.setBalance(BigDecimal.valueOf(150));

        when(cardService.requestCardBlock(1L)).thenReturn(card);

        mockMvc.perform(get("/api/cards/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("150"));

        verify(cardService).requestCardBlock(1L);
    }
}

