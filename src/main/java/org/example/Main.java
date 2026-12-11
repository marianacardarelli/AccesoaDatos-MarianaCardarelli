package org.example;

import org.example.json.ClienteJson;
import org.example.service.FicherosService;

import java.time.LocalDate;
import java.util.List;

public class Main {
    static void main() {
        FicherosService ficherosService = new FicherosService();

        // ===================== H1 =====================
        List<ClienteJson> clientes = ficherosService.leerClientes("src/main/resources/clientes.json");
        IO.println("H1 - Clientes leídos: " + clientes.size());
        for (ClienteJson cliente : clientes) {
            IO.println("  " + cliente.nombre() + " - citas: " + cliente.citas().size());
        }

        // ===================== H2 =====================
        ficherosService.generarAgenda(clientes, LocalDate.of(2026, 2, 18), "agenda_2026-02-18.txt");
        IO.println("H2 - Generado agenda_2026-02-18.txt");
        ficherosService.generarAgenda(clientes, LocalDate.of(2025, 3, 5), "agenda_2025-03-05.txt");
        IO.println("H2 - Generado agenda_2025-03-05.txt (día sin citas)");
    }
}
