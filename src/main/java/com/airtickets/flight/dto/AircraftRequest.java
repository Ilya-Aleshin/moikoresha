package com.airtickets.flight.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AircraftRequest(
        @NotBlank(message = "Модель самолёта обязательна")
        @Size(max = 120)
        String model,

        @NotBlank(message = "Регистрационный номер обязателен")
        @Size(max = 30)
        String registrationNumber,

        @Positive(message = "Количество мест должно быть положительным")
        int seatCount
) {
}
