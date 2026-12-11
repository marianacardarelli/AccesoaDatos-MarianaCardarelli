package org.example.repositories;

import org.example.models.Cita;
import org.hibernate.SessionFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class CitaRepository implements Repository<Cita, Integer> {

    private final SessionFactory sessionFactory;

    public CitaRepository(SessionFactory sf) {
        this.sessionFactory = sf;
    }

    /**
     * Busca una cita por su id. Optional vacío si no existe.
     * Requiere una transacción activa.
     */
    @Override
    public Optional<Cita> findByID(Integer id) {
        return Optional.ofNullable(
                this.sessionFactory.getCurrentSession()
                        .find(Cita.class, id)
        );
    }

    /**
     * Todas las citas ordenadas por id.
     * Requiere una transacción activa.
     */
    @Override
    public List<Cita> findAll() {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Cita c
                        ORDER BY c.id
                        """, Cita.class)
                .getResultList();
    }

    /**
     * Guarda una cita nueva (persist) y la devuelve con su id generado.
     * Requiere una transacción activa.
     */
    @Override
    public Cita save(Cita entity) {
        this.sessionFactory.getCurrentSession()
                .persist(entity);
        return entity;
    }

    /**
     * Borra una cita (remove).
     * Requiere una transacción activa.
     */
    @Override
    public void delete(Cita entity) {
        this.sessionFactory.getCurrentSession()
                .remove(entity);
    }

    /**
     * Citas con importe mayor que el indicado, de mayor a menor importe.
     * Requiere una transacción activa.
     */
    public List<Cita> findImporteMayorQue(BigDecimal minimo) {
        return this.sessionFactory.getCurrentSession()
                .createQuery("""
                        FROM Cita c
                        WHERE c.importe > :minimo
                        ORDER BY c.importe DESC
                        """, Cita.class)
                .setParameter("minimo", minimo)
                .getResultList();
    }
}
