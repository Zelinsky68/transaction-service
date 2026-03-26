package com.bank.transaction.model;

public enum TransactionStatus {
    PENDING,    // В обработке
    COMPLETED,  // Выполнена
    FAILED,     // Ошибка
    CANCELLED   // Отменена
}
