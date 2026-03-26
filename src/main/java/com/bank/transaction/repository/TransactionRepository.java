package com.bank.transaction.repository;

import com.bank.transaction.model.Transaction;
import com.bank.transaction.model.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByTransactionId(String transactionId);
    
    List<Transaction> findByFromAccountId(Long accountId);
    
    List<Transaction> findByToAccountId(Long accountId);
    
    List<Transaction> findByFromAccountIdOrToAccountId(Long accountId1, Long accountId2);
    
    List<Transaction> findByStatus(TransactionStatus status);
    
    List<Transaction> findByFromAccountIdAndStatus(Long accountId, TransactionStatus status);
}
