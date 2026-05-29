# Lottery Backend

Бэкенд-система для проведения лотерейных тиражей.

## Технологический стек

- **Java 17** — основной язык (без Spring/Spring Boot)
- **com.sun.net.httpserver** — встроенный HTTP-сервер Java
- **HikariCP** — пул соединений с БД
- **PostgreSQL 16** — база данных
- **Gson** — сериализация JSON
- **Docker / docker-compose** — запуск окружения

## Архитектура

```
src/main/java/com/lottery/
├── Application.java          # Точка входа, инициализация HTTP-сервера и БД
├── config/
│   └── DatabaseConfig.java   # Настройка HikariCP пула соединений
├── model/
│   ├── Draw.java             # Сущность тиража
│   └── Ticket.java           # Сущность билета
├── repository/
│   ├── DrawRepository.java   # JDBC-запросы для тиражей
│   └── TicketRepository.java # JDBC-запросы для билетов
├── service/
│   ├── DrawService.java      # Бизнес-логика тиражей
│   └── TicketService.java    # Бизнес-логика билетов
├── controller/
│   ├── BaseController.java   # Базовый класс: JSON-ответы, парсинг пути
│   ├── DrawController.java   # HTTP-обработчики тиражей
│   ├── TicketController.java # HTTP-обработчики билетов
│   └── Router.java           # Маршрутизация запросов
└── dto/
    ├── ApiResponse.java      # Обёртка ответа {success, data, error}
    └── CreateTicketRequest.java
```

**Разделение слоёв:**
- `controller` — принимает HTTP-запросы, парсит тело, отдаёт JSON
- `service` — бизнес-логика, валидация, генерация выигрышной комбинации
- `repository` — SQL-запросы к PostgreSQL через JDBC

## Модель данных

```sql
draws
  id                BIGSERIAL PRIMARY KEY
  status            VARCHAR(20)   -- ACTIVE | COMPLETED
  winning_combination VARCHAR(255) -- NULL до завершения тиража
  created_at        TIMESTAMP

tickets
  id          BIGSERIAL PRIMARY KEY
  draw_id     BIGINT REFERENCES draws(id)
  combination VARCHAR(255)  -- "1,5,12,23,34,45" (6 чисел, отсортированы)
  status      VARCHAR(20)   -- PENDING | WIN | LOSE
  created_at  TIMESTAMP

-- Индексы
idx_tickets_draw_id ON tickets(draw_id)
idx_draws_status    ON draws(status)
```

## Бизнес-логика

- Тираж создаётся со статусом **ACTIVE**.
- Билет принимает комбинацию из **6 уникальных чисел от 1 до 45**.
- Купить билет можно только в **ACTIVE** тираж.
- При завершении тиража (`POST /draws/{id}/complete`) система генерирует выигрышную комбинацию случайным образом и обновляет статусы всех билетов:
  - **WIN** — если комбинация билета точно совпадает с выигрышной
  - **LOSE** — иначе
- Тираж нельзя завершить повторно (возвращает 409 Conflict).

## Запуск

### Требования
- Docker Desktop (или Docker + docker-compose)

### Команды

```bash
# Клонировать репозиторий
git clone <repo-url>
cd lottery-backend

# Запустить приложение (сборка + PostgreSQL)
docker-compose up --build

# Остановить
docker-compose down
```

Приложение будет доступно на `http://localhost:8080`.

## API

### Создать тираж
```http
POST /draws
```
```json
// Response 201
{
  "success": true,
  "data": {
    "id": 1,
    "status": "ACTIVE",
    "winningCombination": null,
    "createdAt": "2026-05-29T10:00:00"
  }
}
```

### Получить активные тиражи
```http
GET /draws
```
```json
// Response 200
{
  "success": true,
  "data": [
    { "id": 1, "status": "ACTIVE", "winningCombination": null, "createdAt": "..." }
  ]
}
```

### Купить билет
```http
POST /draws/1/tickets
Content-Type: application/json

{ "combination": [7, 14, 3, 28, 41, 5] }
```
```json
// Response 201
{
  "success": true,
  "data": {
    "id": 1,
    "drawId": 1,
    "combination": "3,5,7,14,28,41",
    "status": "PENDING",
    "createdAt": "..."
  }
}
```
> Числа принимаются в любом порядке, хранятся отсортированными.

### Завершить тираж
```http
POST /draws/1/complete
```
```json
// Response 200
{
  "success": true,
  "data": {
    "id": 1,
    "status": "COMPLETED",
    "winningCombination": "2,9,17,23,38,44",
    "createdAt": "..."
  }
}
```

### Проверить билет
```http
GET /tickets/1
```
```json
// Response 200
{
  "success": true,
  "data": {
    "id": 1,
    "drawId": 1,
    "combination": "3,5,7,14,28,41",
    "status": "LOSE",
    "createdAt": "..."
  }
}
```
> `status` будет `WIN` или `LOSE` после завершения тиража, `PENDING` — до.

## Полный сценарий (curl)

```bash
# 1. Создать тираж
curl -s -X POST http://localhost:8080/draws | jq .

# 2. Купить билет
curl -s -X POST http://localhost:8080/draws/1/tickets \
  -H "Content-Type: application/json" \
  -d '{"combination": [1,2,3,4,5,6]}' | jq .

# 3. Завершить тираж
curl -s -X POST http://localhost:8080/draws/1/complete | jq .

# 4. Проверить результат
curl -s http://localhost:8080/tickets/1 | jq .

# 5. Убедиться, что тираж исчез из активных
curl -s http://localhost:8080/draws | jq .
```

## Коды ошибок

| Код | Описание |
|-----|----------|
| 400 | Неверные данные (неправильная комбинация) |
| 404 | Тираж или билет не найден |
| 409 | Тираж уже завершён |
| 500 | Внутренняя ошибка сервера |
