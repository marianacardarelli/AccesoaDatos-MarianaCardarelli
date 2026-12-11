package org.example;

import org.example.json.ClienteJson;
import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repositories.CitaRepository;
import org.example.repositories.ClienteRepository;
import org.example.service.FicherosService;
import org.example.service.HibernateService;
import org.example.service.JdbcService;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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

        // ===================== HIBERNATE =====================
        SessionFactory sf = SessionFactoryProvider.getSessionFactory();
        IO.println("Hibernate arrancado: entidades validadas contra la BD");
        HibernateService hibernateService = new HibernateService(sf,
                new ClienteRepository(sf), new CitaRepository(sf));

        // ===================== H6 =====================
        Cliente clienteNuevo = new Cliente();
        clienteNuevo.setNombre("Talleres Ruiz");
        clienteNuevo.setTipo("Empresa");
        clienteNuevo.setFechaAlta(LocalDate.now());
        clienteNuevo.setPersonaContacto("Pedro Ruiz");
        clienteNuevo.setTelefonoContacto("611222333");
        clienteNuevo.setUltimaCita(LocalDate.of(2026, 12, 20));

        Cita cita1 = new Cita();
        cita1.setFecha(LocalDate.of(2026, 11, 3));
        cita1.setMotivo("Cambio de aceite");
        cita1.setImporte(new BigDecimal("90.00"));

        Cita cita2 = new Cita();
        cita2.setFecha(LocalDate.of(2026, 12, 20));
        cita2.setMotivo("Revisión de embrague");
        cita2.setImporte(new BigDecimal("560.00"));

        Cliente clienteGuardado = hibernateService.guardarClienteConCitas(clienteNuevo, List.of(cita1, cita2));
        IO.println("H6 - Cliente guardado con id " + clienteGuardado.getId() + ": "
                + clienteGuardado.getNombre() + ", citas: " + clienteGuardado.getCitas().size());

        // ===================== H7 =====================
        Optional<Cliente> ficha = hibernateService.buscarFichaCompleta(clienteGuardado.getId());
        if (ficha.isPresent()) {
            Cliente c = ficha.get();
            IO.println("H7 - Ficha de " + c.getNombre() + " (" + c.getTipo() + "), contacto: "
                    + c.getPersonaContacto() + ", tel: " + c.getTelefonoContacto()
                    + ", última cita: " + c.getUltimaCita());
            for (Cita cita : c.getCitas()) {
                IO.println("  " + cita.getFecha() + " - " + cita.getMotivo() + " - " + cita.getImporte());
            }
        }
        Optional<Cliente> fichaInexistente = hibernateService.buscarFichaCompleta(-1);
        IO.println("H7 - Cliente -1 encontrado: " + fichaInexistente.isPresent());

        // ===================== H8 =====================
        boolean movida = hibernateService.moverCita(cita1.getId(), idLara);
        IO.println("H8 - Cita movida: " + movida);
        Optional<Cliente> fichaRuiz = hibernateService.buscarFichaCompleta(clienteGuardado.getId());
        if (fichaRuiz.isPresent()) {
            IO.println("H8 - " + fichaRuiz.get().getNombre() + " ahora tiene "
                    + fichaRuiz.get().getCitas().size() + " cita(s)");
        }
        Optional<Cliente> fichaLara = hibernateService.buscarFichaCompleta(idLara);
        if (fichaLara.isPresent()) {
            IO.println("H8 - " + fichaLara.get().getNombre() + " ahora tiene "
                    + fichaLara.get().getCitas().size() + " cita(s)");
        }
        boolean movidaInexistente = hibernateService.moverCita(-1, idLara);
        IO.println("H8 - Mover cita inexistente: " + movidaInexistente);

        // ===================== H9 =====================
        List<Cita> caras = hibernateService.citasCaras(new BigDecimal("400"));
        IO.println("H9 - Citas con importe mayor que 400:");
        for (Cita cita : caras) {
            IO.println("  " + cita.getFecha() + " - " + cita.getMotivo() + " - " + cita.getImporte()
                    + " - " + cita.getCliente().getNombre()
                    + " (" + cita.getCliente().getPersonaContacto() + ")");
        }
        List<Cita> ningunaCara = hibernateService.citasCaras(new BigDecimal("10000"));
        IO.println("H9 - Citas con importe mayor que 10000: " + ningunaCara.size());

        // Cerrar la SessionFactory al terminar
        sf.close();
    }
}
