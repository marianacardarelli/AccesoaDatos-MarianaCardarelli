package org.example.json;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CitaJson(
        Integer id,
        LocalDate fecha,
        String motivo,
        BigDecimal importe
) {
}
