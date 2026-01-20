package com.example.bankcards.controller;


import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.PageableUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;



@RestController
@RequestMapping("api/cards")
public class UserCardController {
    private CardService cardService;

    public UserCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<Page<CardResponse>> getUserCards(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String[] sort) {

        Page<CardResponse> cards = cardService.getUserCards(PageRequest.of(page, size,
                Sort.by(PageableUtils.parseSort(sort))));
        return new ResponseEntity<>(cards, HttpStatus.OK);
    }

    @PostMapping("/{cardId}")
    public ResponseEntity<Card> blockCard(@PathVariable Long cardId) {
        Card card = cardService.requestCardBlock(cardId);
        return new ResponseEntity<>(card, HttpStatus.OK);
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable Long cardId) {
        Card card = cardService.requestCardBlock(cardId);
        BigDecimal balance = card.getBalance();
        return new ResponseEntity<>(balance, HttpStatus.OK);
    }








}
