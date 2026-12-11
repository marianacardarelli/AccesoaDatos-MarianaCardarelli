package org.example.service;

import org.example.json.CitaJson;
import org.example.json.ClienteJson;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3309/ad";
    private static final String USUARIO = "user";
    private static final String PASSWORD = "pwd";

    /**
     * H3. Inserta en la BD los clientes (y sus citas) que no existan todavía
     * (mismo nombre y misma persona de contacto).
     * Devuelve el número de clientes insertados.
     */
    public int importarClientes(List<ClienteJson> clientes) {
        // 1. Validación
        if (clientes == null) {
            throw new IllegalArgumentException("La lista de clientes es obligatoria");
        }
        // 2. Sentencias SQL
        String sqlExiste = "select cliente.id from cliente where cliente.nombre = ? and cliente.persona_contacto = ?";
        String sqlCliente = "insert into cliente (nombre, tipo, fecha_alta, persona_contacto, telefono_contacto, ultima_cita) values (?, ?, ?, ?, ?, ?)";
        String sqlCita = "insert into cita (fecha, motivo, importe, cliente_id) values (?, ?, ?, ?)";

        int insertados = 0;
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, PASSWORD);
             PreparedStatement pstExiste = conn.prepareStatement(sqlExiste);
             PreparedStatement pstCliente = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement pstCita = conn.prepareStatement(sqlCita)) {

            for (ClienteJson cliente : clientes) {
                // 3. ¿Existe ya el cliente?
                pstExiste.setString(1, cliente.nombre());
                pstExiste.setString(2, cliente.personaContacto());
                boolean existe;
                try (ResultSet rs = pstExiste.executeQuery()) {
                    existe = rs.next();
                }
                if (existe) {
                    continue;
                }

                // 4. Insertar el cliente
                pstCliente.setString(1, cliente.nombre());
                pstCliente.setString(2, cliente.tipo());
                if (cliente.fechaAlta() == null) {
                    pstCliente.setNull(3, Types.DATE);
                } else {
                    pstCliente.setDate(3, Date.valueOf(cliente.fechaAlta()));
                }
                pstCliente.setString(4, cliente.personaContacto());
                pstCliente.setString(5, cliente.telefonoContacto());
                if (cliente.ultimaCita() == null) {
                    pstCliente.setNull(6, Types.DATE);
                } else {
                    pstCliente.setDate(6, Date.valueOf(cliente.ultimaCita()));
                }
                pstCliente.executeUpdate();

                // 5. Recuperar el id generado del cliente
                int idCliente;
                try (ResultSet rsClave = pstCliente.getGeneratedKeys()) {
                    rsClave.next();
                    idCliente = rsClave.getInt(1);
                }

                // 6. Insertar sus citas
                for (CitaJson cita : cliente.citas()) {
                    pstCita.setDate(1, Date.valueOf(cita.fecha()));
                    pstCita.setString(2, cita.motivo());
                    pstCita.setBigDecimal(3, cita.importe());
                    pstCita.setInt(4, idCliente);
                    pstCita.executeUpdate();
                }

                insertados++;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return insertados;
    }

    /**
     * H4. Registra una cita para un cliente existente y actualiza su ultima_cita.
     * O se hacen las dos operaciones o ninguna (transacción manual).
     * Devuelve false si el cliente no existe (no se modifica nada).
     */
    public boolean registrarCita(Integer idCliente, LocalDate fecha, String motivo, BigDecimal importe) {
        // 1. Validación
        if (idCliente == null) {
            throw new IllegalArgumentException("El id del cliente es obligatorio");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la cita es obligatoria");
        }
        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El importe es obligatorio y no puede ser negativo");
        }
        // 2. Sentencias SQL
        String sqlExiste = "select cliente.id from cliente where cliente.id = ?";
        String sqlCita = "insert into cita (fecha, motivo, importe, cliente_id) values (?, ?, ?, ?)";
        String sqlUltimaCita = "update cliente set ultima_cita = ? where cliente.id = ?";

        try (Connection conn = DriverManager.getConnection(URL, USUARIO, PASSWORD)) {
            // 3. Comprobar que el cliente existe
            try (PreparedStatement pstExiste = conn.prepareStatement(sqlExiste)) {
                pstExiste.setInt(1, idCliente);
                try (ResultSet rs = pstExiste.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                }
            }

            // 4. Transacción: insertar la cita y actualizar ultima_cita
            conn.setAutoCommit(false);
            try (PreparedStatement pstCita = conn.prepareStatement(sqlCita);
                 PreparedStatement pstUltimaCita = conn.prepareStatement(sqlUltimaCita)) {

                pstCita.setDate(1, Date.valueOf(fecha));
                pstCita.setString(2, motivo);
                pstCita.setBigDecimal(3, importe);
                pstCita.setInt(4, idCliente);
                pstCita.executeUpdate();

                pstUltimaCita.setDate(1, Date.valueOf(fecha));
                pstUltimaCita.setInt(2, idCliente);
                pstUltimaCita.executeUpdate();

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * H5. Importe total facturado por cada cliente, identificado por su id.
     * Los clientes sin citas no aparecen en el mapa.
     */
    public Map<Integer, BigDecimal> facturacionPorCliente() {
        String sql = "select cita.cliente_id, sum(cita.importe) from cita group by cita.cliente_id";
        Map<Integer, BigDecimal> facturacion = new HashMap<>();
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, PASSWORD);
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                facturacion.put(rs.getInt(1), rs.getBigDecimal(2));
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return facturacion;
    }

    /**
     * Método de ayuda para el Main: devuelve el id del cliente con ese nombre,
     * o null si no existe. Se asume que el nombre no se repite.
     */
    public Integer buscarIdClientePorNombre(String nombre) {
        // 1. Validación
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        // 2. Consulta
        String sql = "select cliente.id from cliente where cliente.nombre = ?";
        try (Connection conn = DriverManager.getConnection(URL, USUARIO, PASSWORD);
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setString(1, nombre);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
