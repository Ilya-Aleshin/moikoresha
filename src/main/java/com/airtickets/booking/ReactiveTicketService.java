package com.airtickets.booking;

import io.r2dbc.spi.Row;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Service;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class ReactiveTicketService {
    private final DatabaseClient database;
    private final ObjectMapper objectMapper;
    private final String kafkaBootstrapServers;

    public ReactiveTicketService(DatabaseClient database, ObjectMapper objectMapper,
                                 @Value("${spring.kafka.bootstrap-servers}") String kafkaBootstrapServers) {
        this.database = database;
        this.objectMapper = objectMapper;
        this.kafkaBootstrapServers = kafkaBootstrapServers;
    }

    public Mono<Ticket> findById(long id) {
        return database.sql("SELECT * FROM tickets WHERE id = :id")
                .bind("id", id)
                .map((row, metadata) -> toTicket(row))
                .one();
    }

    public Flux<Ticket> findByPassengerId(long passengerId) {
        return database.sql("SELECT * FROM tickets WHERE passenger_id = :passengerId ORDER BY id")
                .bind("passengerId", passengerId)
                .map((row, metadata) -> toTicket(row))
                .all();
    }

    public Flux<TicketEvent> ticketEvents() {
        Map<String, Object> properties = new HashMap<>();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafkaBootstrapServers);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, "ticket-booking-reactive-view");
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);

        ReceiverOptions<String, String> options = ReceiverOptions.<String, String>create(properties)
                .subscription(Set.of(KafkaTicketEventListener.TOPIC));

        return KafkaReceiver.create(options)
                .receive()
                .map(record -> {
                    try {
                        return objectMapper.readValue(record.value(), TicketEvent.class);
                    } catch (Exception error) {
                        throw new IllegalStateException("Could not read ticket event", error);
                    }
                });
    }

    private Ticket toTicket(Row row) {
        return new Ticket(
                row.get("id", Long.class),
                row.get("passenger_id", Long.class),
                row.get("flight_id", Long.class),
                row.get("seat_number", String.class),
                row.get("price", java.math.BigDecimal.class),
                TicketStatus.valueOf(row.get("status", String.class)),
                row.get("created_at", OffsetDateTime.class).toInstant()
        );
    }
}
