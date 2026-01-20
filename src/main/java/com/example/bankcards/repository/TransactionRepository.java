package com.example.bankcards.repository;

import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.TransactionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface TransactionRepository extends CrudRepository<Transaction, Long> {
    Page<Transaction> findByFromCardUserIdOrToCardUserId(Long fromUserId, Long toUserId, Pageable pageable);
    Page<Transaction> findByStatus(TransactionStatus status, Pageable pageable);


}
