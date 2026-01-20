package com.example.bankcards.mapper;

import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.util.CardCryptoUtil;
import com.example.bankcards.util.CardMaskUtil;
import org.springframework.stereotype.Component;


@Component
public class CardMapper {
    public CardResponse toCardResponse(Card card) {
        String plain = CardCryptoUtil.decrypt(card.getEncryptedCardNumber());
        String masked = CardMaskUtil.mask(plain);
        return new CardResponse(
                card.getId(),
                masked,
                card.getUser().getId(),
                card.getExpiryDate(),
                card.getStatus(),
                card.getBalance());
    }


}
