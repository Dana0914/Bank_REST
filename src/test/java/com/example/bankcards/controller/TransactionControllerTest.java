package com.example.bankcards.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.bankcards.dto.TransactionRequest;
import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionControllerTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(transactionController).build();
    }

    @Test
    void transferBetweenCards_success() throws Exception {
        TransactionRequest request = new TransactionRequest();
        request.setFromCardId(1L);
        request.setToCardId(2L);
        request.setAmount(BigDecimal.valueOf(100));

        Card fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setEncryptedCardNumber("from123");

        Card toCard = new Card();
        toCard.setId(2L);
        toCard.setEncryptedCardNumber("to123");

        TransactionResponse response = new TransactionResponse();
        response.setId(10L);
        response.setFromCardNumber(fromCard);
        response.setToCardNumber(toCard);
        response.setAmount(BigDecimal.valueOf(100));

        when(transactionService.transferBetweenCards(any(TransactionRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.fromCardNumber.id").value(1))
                .andExpect(jsonPath("$.fromCardNumber.encryptedCardNumber").value("from123"))
                .andExpect(jsonPath("$.toCardNumber.id").value(2))
                .andExpect(jsonPath("$.toCardNumber.encryptedCardNumber").value("to123"))
                .andExpect(jsonPath("$.amount").value(100));


        verify(transactionService).transferBetweenCards(any(TransactionRequest.class));
    }
}

