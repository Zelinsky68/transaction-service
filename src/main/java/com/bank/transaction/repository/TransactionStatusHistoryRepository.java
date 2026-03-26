package com.bank.transaction.repository;

import com.bank.transaction.model.TransactionStatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionStatusHistoryRepository extends JpaRepository<TransactionStatusHistory, Long> {
    
    List<TransactionStatusHistory> findByTransactionIdOrderByChangedAtDesc(Long transactionId);
}
