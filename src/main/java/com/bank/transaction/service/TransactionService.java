package com.bank.transaction.service;

import com.bank.transaction.dto.TransactionRequestDTO;
import com.bank.transaction.dto.TransactionResponseDTO;
import com.bank.transaction.exception.InsufficientFundsException;
import com.bank.transaction.exception.TransactionNotFoundException;
import com.bank.transaction.mapper.TransactionMapper;
import com.bank.transaction.model.Transaction;
import com.bank.transaction.model.TransactionStatus;
import com.bank.transaction.model.TransactionStatusHistory;
import com.bank.transaction.repository.TransactionRepository;
import com.bank.transaction.repository.TransactionStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final TransactionStatusHistoryRepository statusHistoryRepository;
    private final TransactionMapper transactionMapper;
    
    // TODO: Добавить Feign клиент для проверки баланса в Account Service
    // TODO: Добавить Feign клиент для обновления баланса в Account Service
    
    @Transactional
    public TransactionResponseDTO createTransaction(TransactionRequestDTO requestDTO) {
        log.info("Creating transaction from account {} to account {}, amount: {}", 
            requestDTO.getFromAccountId(), requestDTO.getToAccountId(), requestDTO.getAmount());
        
        // Проверяем, что счета разные
        if (requestDTO.getFromAccountId().equals(requestDTO.getToAccountId())) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        
        // Проверяем положительную сумму
        if (requestDTO.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        
        // TODO: Проверить баланс через Account Service
        // checkBalance(requestDTO.getFromAccountId(), requestDTO.getAmount());
        
        Transaction transaction = transactionMapper.toEntity(requestDTO);
        transaction.setTransactionId(generateTransactionId());
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction created with ID: {}, transaction ID: {}", 
            savedTransaction.getId(), savedTransaction.getTransactionId());
        
        return transactionMapper.toResponseDTO(savedTransaction);
    }
    
    @Transactional
    public TransactionResponseDTO processTransaction(Long transactionId) {
        log.info("Processing transaction: {}", transactionId);
        
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found: " + transactionId));
        
        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction already processed: " + transaction.getStatus());
        }
        
        try {
            // TODO: Выполнить перевод через Account Service
            // debitFromAccount(transaction.getFromAccountId(), transaction.getAmount());
            // creditToAccount(transaction.getToAccountId(), transaction.getAmount());
            
            transaction.complete();
            saveStatusHistory(transaction, "Transaction completed successfully");
            
            log.info("Transaction {} completed successfully", transactionId);
            
        } catch (InsufficientFundsException e) {
            transaction.fail("Insufficient funds: " + e.getMessage());
            saveStatusHistory(transaction, e.getMessage());
            log.error("Transaction {} failed: insufficient funds", transactionId);
            throw e;
            
        } catch (Exception e) {
            transaction.fail("Unexpected error: " + e.getMessage());
            saveStatusHistory(transaction, e.getMessage());
            log.error("Transaction {} failed: {}", transactionId, e.getMessage());
            throw new RuntimeException("Transaction processing failed", e);
        }
        
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return transactionMapper.toResponseDTO(updatedTransaction);
    }
    
    @Transactional(readOnly = true)
    public TransactionResponseDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with ID: " + id));
        return transactionMapper.toResponseDTO(transaction);
    }
    
    @Transactional(readOnly = true)
    public TransactionResponseDTO getTransactionByTransactionId(String transactionId) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new TransactionNotFoundException("Transaction not found with ID: " + transactionId));
        return transactionMapper.toResponseDTO(transaction);
    }
    
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByFromAccountIdOrToAccountId(accountId, accountId).stream()
                .map(transactionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> getAllTransactions() {
        return transactionRepository.findAll().stream()
                .map(transactionMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
    
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private void saveStatusHistory(Transaction transaction, String reason) {
        TransactionStatusHistory history = new TransactionStatusHistory();
        history.setTransactionId(transaction.getId());
        history.setOldStatus(transaction.getStatus().name());
        history.setNewStatus(transaction.getStatus().name());
        history.setReason(reason);
        statusHistoryRepository.save(history);
    }
}
