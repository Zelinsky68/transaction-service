# Transaction Service

Микросервис для управления банковскими транзакциями. Позволяет создавать переводы между счетами, обрабатывать их и отслеживать статус.

## 🛠 Технологии

- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- PostgreSQL
- Flyway
- MapStruct
- Lombok
- Docker

## 🚀 Запуск локально

### Требования
- JDK 17
- Maven
- PostgreSQL 15+

### Настройка базы данных

```bash
# Создание базы данных
sudo -u postgres psql

# В psql выполнить:
CREATE USER transaction_service WITH PASSWORD 'transaction_pass_123';
CREATE DATABASE transaction_db OWNER transaction_service;
GRANT ALL PRIVILEGES ON DATABASE transaction_db TO transaction_service;
\c transaction_db;
GRANT ALL ON SCHEMA public TO transaction_service;
\q
