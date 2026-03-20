package com.example.bankcards.controller;


import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.PageableUtils;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/admin/cards")
public class AdminCardController {
    private final CardService cardService;

    public AdminCardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    public ResponseEntity<CardResponse> createCard() {
        CardResponse cardResponse = cardService.createCard();
        return ResponseEntity.status(HttpStatus.CREATED).body(cardResponse);

    }

    @GetMapping
    public ResponseEntity<Page<CardResponse>> getAllCards(@RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "10") int size,
                                                          @RequestParam(defaultValue = "id,asc") String[] sort) {
        Page<CardResponse> cards = cardService.findCards(PageRequest.of(page, size,
                Sort.by(PageableUtils.parseSort(sort))));
        return ResponseEntity.status(HttpStatus.OK).body(cards);
    }


    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponse> getCardById(@PathVariable Long cardId) {
        CardResponse cardResponse = cardService.findCardById(cardId);
        return ResponseEntity.status(HttpStatus.OK).body(cardResponse);
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCardById(@PathVariable Long cardId) {
        cardService.deleteCard(cardId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @PatchMapping("/{cardId}/status")
    public ResponseEntity<Card> changeCardStatus(@Valid
                                                 @PathVariable Long cardId,
                                                 @RequestParam CardStatus cardStatus) {
        Card card = cardService.changeCardStatus(cardId, cardStatus);
        return ResponseEntity.ok(card);
    }
}
