package org.example;

import org.example.json.ClienteJson;
import org.example.service.FicherosService;
import org.example.service.JdbcService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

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

        // ===================== H3 =====================
        JdbcService jdbcService = new JdbcService();
        int insertados = jdbcService.importarClientes(clientes);
        IO.println("H3 - Primera importación, clientes insertados: " + insertados);
        int insertadosSegunda = jdbcService.importarClientes(clientes);
        IO.println("H3 - Segunda importación, clientes insertados: " + insertadosSegunda);

        // ===================== H4 =====================
        Integer idLara = jdbcService.buscarIdClientePorNombre("Transportes Lara");
        boolean registrada = jdbcService.registrarCita(idLara, LocalDate.of(2026, 12, 15),
                "Revisión de frenos", new BigDecimal("120.00"));
        IO.println("H4 - Cita registrada (cliente existente): " + registrada);
        boolean registradaInexistente = jdbcService.registrarCita(-1, LocalDate.of(2026, 12, 15),
                "Revisión de frenos", new BigDecimal("120.00"));
        IO.println("H4 - Cita registrada (cliente inexistente): " + registradaInexistente);

        // ===================== H5 =====================
        Map<Integer, BigDecimal> facturacion = jdbcService.facturacionPorCliente();
        IO.println("H5 - Facturación por cliente:");
        for (Integer id : facturacion.keySet()) {
            IO.println("  Cliente id " + id + ": " + facturacion.get(id));
        }
    }
}
