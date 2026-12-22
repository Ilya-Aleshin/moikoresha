# ЛР4–ЛР5: Flight Management

## Реализовано

- Kafka consumer читает `ticket-events`.
- Consumer group: `flight-management-consumer` (отдельно от `ticket-booking-reactive-view`).
- Поддерживаются `TICKET_BOOKED` и `TICKET_CANCELLED`.
- JSON читается как строка через Jackson 3 (`tools.jackson.databind.ObjectMapper`).
- Таблица `processed_ticket_events` хранит `event_id` и данные события.
- `event_id` — первичный ключ. Повторная доставка того же события не обрабатывается повторно.
- Запись о событии и обработка выполняются в одной PostgreSQL-транзакции.
- Consumer не создаёт Ticket и не меняет счётчики мест. Занятость/свободность мест по-прежнему определяется по текущим строкам `tickets` со статусом `BOOKED` через `BookingRepository.countBookedTickets`.
- Существующий SSE endpoint Booking `GET /api/reactive/ticket-events` сохранён; его не нужно дублировать во Flight Management.

## Запуск

В PowerShell из корня проекта:

```powershell
docker compose up -d
docker compose ps
.\mvnw.cmd clean test
.\mvnw.cmd spring-boot:run
```

Убедись, что Kafka доступна на `localhost:9092`, PostgreSQL — на `localhost:5433`.

При первом запуске Flyway применит `V3__create_processed_ticket_events.sql`.

## Проверка обработки покупки и отмены

1. Создай пассажира, самолёт и рейс, если база пустая.
2. Купи билет через существующий Booking API.
3. В логах приложения найди `TICKET_BOOKED processed`.
4. Отмени билет.
5. В логах найди `TICKET_CANCELLED processed`.

Проверить сохранённые события в PostgreSQL:

```sql
SELECT event_id, event_type, ticket_id, flight_id, seat_number,
       occurred_at, processed_at
FROM processed_ticket_events
ORDER BY processed_at;
```

Проверить, что consumer не создаёт дубликаты билетов:

```sql
SELECT id, flight_id, seat_number, status
FROM tickets
ORDER BY id;
```

Доступность мест остаётся вычисляемой из `tickets`:

```sql
SELECT flight_id, COUNT(*) AS booked_seats
FROM tickets
WHERE status = 'BOOKED'
GROUP BY flight_id;
```

## Проверка идемпотентности

Можно отправить одно и то же событие два раза вручную. В PowerShell:

```powershell
$event = '{"eventId":"11111111-1111-4111-8111-111111111111","type":"TICKET_BOOKED","ticketId":1,"passengerId":1,"flightId":1,"seatNumber":"1A","price":150.00,"occurredAt":"2026-12-22T10:00:00Z"}'
$line = "1:11111111-1111-4111-8111-111111111111:" + $event
$line | docker exec -i airtickets-kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic ticket-events --property parse.key=true --property key.separator=:
$line | docker exec -i airtickets-kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic ticket-events --property parse.key=true --property key.separator=:
```

Второе сообщение должно дать в логах `Duplicate ticket event ignored`.

Проверить, что в таблице только одна запись для UUID:

```sql
SELECT event_id, COUNT(*)
FROM processed_ticket_events
WHERE event_id = '11111111-1111-4111-8111-111111111111'
GROUP BY event_id;
```

Ожидается одна строка с `count = 1`.

Примечание: ручной тест проверяет повторную доставку события, но он не создаёт и не изменяет реальный билет. Для проверки реальной занятости/освобождения места используй покупку и отмену через Booking API.

## Что важно для совместной работы

- Не меняй имя topic `ticket-events`.
- Не меняй формат JSON producer без согласования.
- Не используй consumer group `ticket-booking-reactive-view`: это отдельная группа SSE-потока Booking.
- Не создавай второй Ticket и не обновляй счётчики мест из consumer.
