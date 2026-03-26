package com.bank.transaction.model;

public enum TransactionType {
    TRANSFER,   // Перевод между счетами
    DEPOSIT,    // Пополнение
    WITHDRAWAL, // Снятие
    PAYMENT     // Платеж
}

