package com.example.bankcards.controller;


import com.example.bankcards.dto.TransactionRequest;
import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<TransactionResponse> transferBetweenCards(@Valid
            @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = transactionService
                .transferBetweenCards(transactionRequest);
        return new ResponseEntity<>(transactionResponse, HttpStatus.CREATED);

    }

}
