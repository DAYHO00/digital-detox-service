package com.example.detox.common;

import java.time.*;
import java.time.temporal.TemporalAdjusters;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Api {
    public static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private Api() {}

    public static ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    public static String required(String value, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw error(HttpStatus.BAD_REQUEST, "입력값 길이를 확인해 주세요.");
        }
        return value.strip();
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC).truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    public static LocalDate today(LocalDateTime utc) {
        return utc.atOffset(ZoneOffset.UTC).atZoneSameInstant(SEOUL).toLocalDate();
    }

    public static LocalDate week(LocalDateTime utc) {
        return today(utc).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static LocalDateTime boundary(LocalDate date) {
        return date.atStartOfDay(SEOUL).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime();
    }
}
