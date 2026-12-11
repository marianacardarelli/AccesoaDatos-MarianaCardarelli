package org.example.repositories;

import org.example.models.Cliente;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

public class ClienteRepository implements Repository<Cliente, Integer> {

    private final SessionFactory sessionFactory;

    public ClienteRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    /**
     * Busca un cliente por su id. Optional vacío si no existe.
     * Requiere una transacción activa.
     */
    @Override
    public Optional<Cliente> findByID(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession()
                        .find(Cliente.class, id)
        );
    }

    /**
     * Todos los clientes ordenados por id.
     * Requiere una transacción activa.
     */
    @Override
    public List<Cliente> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Cliente c
                        ORDER BY c.id
                        """, Cliente.class)
                .getResultList();
    }

    /**
     * Guarda un cliente nuevo (persist) y lo devuelve con su id generado.
     * Requiere una transacción activa.
     */
    @Override
    public Cliente save(Cliente entity) {
        this.sessionFactory.getCurrentSession()
                .persist(entity);
        return entity;
    }

    /**
     * Borra un cliente (remove).
     * Requiere una transacción activa.
     */
    @Override
    public void delete(Cliente entity) {
        this.sessionFactory.getCurrentSession()
                .remove(entity);
    }
}
