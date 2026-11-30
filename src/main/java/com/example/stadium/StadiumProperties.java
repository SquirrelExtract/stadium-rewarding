package com.example.stadium;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** Binds the "stadium" section of application.yml. */
@ConfigurationProperties(prefix = "stadium")
public record StadiumProperties(List<Stand> stands) {

    public record Stand(
            String position,
            BigDecimal discountPrice,
            List<String> reservedSeats) {
    }
}
