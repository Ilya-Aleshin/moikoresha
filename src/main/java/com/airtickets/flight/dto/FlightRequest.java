
package com.airtickets.flight.dto;

import com.airtickets.flight.entity.FlightStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FlightRequest(

        @NotBlank(message = "Номер рейса обязателен")
        @Size(max = 10, message = "Номер рейса не должен превышать 10 символов")
        String flightNumber,

        @NotBlank(message = "Аэропорт отправления обязателен")
        @Size(max = 100)
        String departureAirport,

        @NotBlank(message = "Аэропорт прибытия обязателен")
        @Size(max = 100)
        String arrivalAirport,

        @NotNull(message = "Время отправления обязательно")
        @Future(message = "Время отправления должно быть в будущем")
        LocalDateTime departureTime,

        @NotNull(message = "Время прибытия обязательно")
        @Future(message = "Время прибытия должно быть в будущем")
        LocalDateTime arrivalTime,

        @NotNull(message = "Статус рейса обязателен")
        FlightStatus status,

        @NotNull(message = "Самолёт обязателен")
        @Positive(message = "ID самолёта должен быть положительным")
        Long aircraftId,

        @NotNull(message = "Цена билета обязательна")
        @DecimalMin(value = "0.01", message = "Цена билета должна быть больше нуля")
        @Digits(integer = 8, fraction = 2,
                message = "Цена должна содержать не более двух знаков после запятой")
        BigDecimal ticketPrice

) {
}
