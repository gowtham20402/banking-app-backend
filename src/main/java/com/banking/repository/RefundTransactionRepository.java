package com.banking.repository;

import com.banking.entity.RefundTransaction;
import com.banking.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefundTransactionRepository extends JpaRepository<RefundTransaction, Long> {
    List<RefundTransaction> findByAccount(Account account);
    List<RefundTransaction> findByAccountOrderByTransactionDateDesc(Account account);
    List<RefundTransaction> findAllByOrderByTransactionDateDesc();
    List<RefundTransaction> findByTransactionType(String transactionType);
    List<RefundTransaction> findByStatus(String status);
}

