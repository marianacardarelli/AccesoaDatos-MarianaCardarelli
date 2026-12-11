package org.example.service;

import org.example.models.Cita;
import org.example.models.Cliente;
import org.example.repositories.CitaRepository;
import org.example.repositories.ClienteRepository;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class HibernateService {

    private final SessionFactory sf;
    private final ClienteRepository clienteRepo;
    private final CitaRepository citaRepo;

    public HibernateService(SessionFactory sf, ClienteRepository clienteRepo,
                            CitaRepository citaRepo) {
        this.sf = sf;
        this.clienteRepo = clienteRepo;
        this.citaRepo = citaRepo;
    }

    /**
     * H6. Guarda un cliente nuevo junto con sus citas en una sola operación
     * (persist del cliente + CascadeType.PERSIST en sus citas).
     * Devuelve el cliente guardado, ya con su id.
     */
    public Cliente guardarClienteConCitas(Cliente cliente, List<Cita> citas) {
        // 1. Validación
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente es obligatorio");
        }
        if (cliente.getId() != null) {
            throw new IllegalArgumentException("El cliente debe ser nuevo (sin id)");
        }
        if (cliente.getNombre() == null) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio");
        }
        if (cliente.getTipo() == null) {
            throw new IllegalArgumentException("El tipo del cliente es obligatorio");
        }
        if (cliente.getPersonaContacto() == null) {
            throw new IllegalArgumentException("La persona de contacto es obligatoria");
        }
        if (citas == null) {
            throw new IllegalArgumentException("La lista de citas es obligatoria (puede estar vacía)");
        }
        for (Cita cita : citas) {
            if (cita.getFecha() == null) {
                throw new IllegalArgumentException("La fecha de la cita es obligatoria");
            }
            if (cita.getImporte() == null) {
                throw new IllegalArgumentException("El importe de la cita es obligatorio");
            }
        }
        // 2. Relacionar los dos lados
        for (Cita cita : citas) {
            cita.setCliente(cliente);
            cliente.getCitas().add(cita);
        }
        // 3. Transacción
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            clienteRepo.save(cliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }

    /**
     * H7. Ficha completa de un cliente con todas sus citas (cargadas por EAGER).
     * Optional vacío si el cliente no existe.
     */
    public Optional<Cliente> buscarFichaCompleta(Integer idCliente) {
        // 1. Validación
        if (idCliente == null) {
            throw new IllegalArgumentException("El id del cliente es obligatorio");
        }
        // 2. Transacción
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            Optional<Cliente> cliente = clienteRepo.findByID(idCliente);
            tx.commit();
            return cliente;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }

    /**
     * H8. Pasa una cita al cliente de destino, conservando fecha, motivo e importe.
     * Devuelve false (sin cambiar nada) si la cita o el cliente no existen,
     * o si la cita ya pertenece a ese cliente.
     */
    public boolean moverCita(Integer idCita, Integer idClienteDestino) {
        // 1. Validación
        if (idCita == null) {
            throw new IllegalArgumentException("El id de la cita es obligatorio");
        }
        if (idClienteDestino == null) {
            throw new IllegalArgumentException("El id del cliente de destino es obligatorio");
        }
        // 2. Transacción
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            Optional<Cita> optCita = citaRepo.findByID(idCita);
            Optional<Cliente> optDestino = clienteRepo.findByID(idClienteDestino);
            if (optCita.isEmpty() || optDestino.isEmpty()) {
                tx.commit();
                return false;
            }
            Cita cita = optCita.get();
            Cliente destino = optDestino.get();
            Cliente origen = cita.getCliente();
            if (origen.getId().equals(destino.getId())) {
                tx.commit();
                return false;
            }
            // Actualizar los dos lados de la relación (dirty checking en el commit)
            origen.getCitas().removeIf(c -> c.getId().equals(idCita));
            cita.setCliente(destino);
            destino.getCitas().add(cita);
            tx.commit();
            return true;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }

    /**
     * H9. Citas cuyo importe supera el mínimo indicado, de mayor a menor importe.
     * Cada cita trae su cliente cargado (EAGER). Lista vacía si no hay ninguna.
     */
    public List<Cita> citasCaras(BigDecimal importeMinimo) {
        // 1. Validación
        if (importeMinimo == null || importeMinimo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El importe mínimo es obligatorio y no puede ser negativo");
        }
        // 2. Transacción
        Transaction tx = sf.getCurrentSession().beginTransaction();
        try {
            List<Cita> citas = citaRepo.findImporteMayorQue(importeMinimo);
            tx.commit();
            return citas;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        }
    }
}
