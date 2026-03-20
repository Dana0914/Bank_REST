# Система управления банковскими картами

## Описание проекта

Проект представляет собой **REST API для управления банковскими картами, пользователями и транзакциями**.  
API реализует роли **ADMIN** и **USER** с различными правами доступа.

### Основные возможности

**Администратор (ADMIN):**
- Создание, блокировка, активация и удаление карт
- Управление пользователями (CRUD)
- Просмотр всех карт и транзакций

**Пользователь (USER):**
- Просмотр своих карт с пагинацией и фильтрацией
- Запрос блокировки карты
- Переводы между своими картами
- Просмотр баланса по картам

### Безопасность
- Аутентификация и авторизация через **JWT**
- Ролевой доступ к эндпоинтам
- Шифрование номеров карт
- Маскирование номеров карт в ответах



## Структура проекта
src/
├─ main/
│ ├─ java/com/example/bankcards/
│ │ ├─ config/ # Конфигурации Spring, Security, JWT
│ │ ├─ controller/ # REST контроллеры
│ │ ├─ dto/ # Data Transfer Objects
│ │ ├─ entity/ # Сущности: User, Card, Transaction, Role, CardStatus, TransactionStatus
│ │ ├─ exception/ # Кастомные исключения
│ │ ├─ mapper/ # Mapper для DTO и сущностей
│ │ ├─ repository/ # Spring Data JPA репозитории
│ │ ├─ security/ # Security фильтры, JWT utils
│ │ ├─ service/ # Сервисный слой (UserService, CardService, TransactionService)
│ │ └─ util/ # Утилитарные классы
│ └─ resources/
│ ├─ db/migration/ # Liquibase миграции
│ ├─ changelog/ # Основные changelog файлы
│ ├─ schema.sql # Схема БД
│ └─ application.yml # Конфигурация приложения
├─ test/java/com/example/bankcards/
│ ├─ controller/ # Тесты контроллеров
│ └─ service/ # Тесты сервисов
docker-compose.yml # dev окружение с БД
pom.xml # Maven зависимости и плагины
README_docs.md # OpenAPI спецификация и описание API
README_migration.md # Документация по миграциям БД
README_resources.md # Описание статических ресурсов
README_bank_rest.md # Этот файл
target/ # Собранные артефакты


---

## Используемые технологии

- Java 17+
- Spring Boot, Spring Security, Spring Data JPA
- PostgreSQL
- Liquibase для миграций
- Docker / Docker Compose
- JWT для аутентификации
- Swagger / OpenAPI для документации
- JUnit + Mockito для тестирования

---

## Настройка и запуск проекта

1. Клонировать репозиторий:
`
git clone <repo-url> 

2. Настроить application.yml с параметрами БД и JWT.

3. Запустить Docker Compose для базы данных:

docker-compose up -d

4.Собрать проект и запустить:
mvn clean install
mvn spring-boot:run

5.Swagger UI доступен по адресу:
http://localhost:8080/swagger-ui.html

## Тестирование

* Юнит-тесты лежат в src/test/java/com/example/bankcards/
* Запуск всех тестов:

mvn test

* Используются MockMvc для тестирования контроллеров и Mockito для моков сервисов.

## Документация API

* Все эндпоинты описаны в docs/openapi.yaml

* Использовать Swagger UI или любой OpenAPI клиент для просмотра и тестирования.







