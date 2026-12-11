package org.example.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.json.CitaJson;
import org.example.json.ClienteJson;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FicherosService {

    /**
     * H1. Lee el fichero JSON de clientes y lo devuelve como lista de records.
     */
    public List<ClienteJson> leerClientes(String ruta) {
        // 1. Validación
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta del fichero es obligatoria");
        }
        // 2. Lectura con Jackson
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        try {
            ClienteJson[] array = mapper.readValue(new File(ruta), ClienteJson[].class);
            return List.of(array);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * H2. Escribe en un fichero de texto la agenda de la fecha indicada:
     * una línea "nombre - motivo" por cita, ordenadas por nombre de cliente.
     * Si ese día no hay citas, el fichero lo indica.
     */
    public void generarAgenda(List<ClienteJson> clientes, LocalDate fecha, String rutaSalida) {
        // 1. Validación
        if (clientes == null) {
            throw new IllegalArgumentException("La lista de clientes es obligatoria");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha es obligatoria");
        }
        if (rutaSalida == null) {
            throw new IllegalArgumentException("La ruta de salida es obligatoria");
        }
        // 2. Citas de la fecha indicada
        List<String> lineasCitas = new ArrayList<>();
        for (ClienteJson cliente : clientes) {
            for (CitaJson cita : cliente.citas()) {
                if (cita.fecha().equals(fecha)) {
                    lineasCitas.add(cliente.nombre() + " - " + cita.motivo());
                }
            }
        }
        // 3. Ordenar por nombre de cliente (cada línea empieza por el nombre)
        Collections.sort(lineasCitas);
        // 4. Contenido del fichero
        List<String> contenido = new ArrayList<>();
        contenido.add("AGENDA DEL " + fecha);
        contenido.add("====================");
        if (lineasCitas.isEmpty()) {
            contenido.add("No hay citas para este día");
        } else {
            contenido.addAll(lineasCitas);
        }
        contenido.add("");
        contenido.add("Total de citas: " + lineasCitas.size());
        // 5. Escritura del fichero
        try {
            Files.write(Path.of(rutaSalida), contenido);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
