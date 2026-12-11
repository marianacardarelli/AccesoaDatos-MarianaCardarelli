package org.example.json;

import java.time.LocalDate;
import java.util.List;

public record ClienteJson(
        Integer id,
        String nombre,
        String tipo,
        LocalDate fechaAlta,
        String personaContacto,
        String telefonoContacto,
        LocalDate ultimaCita,
        List<CitaJson> citas
) {
}
