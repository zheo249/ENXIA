package edu.example.studentperformance;

import java.util.List;

/**
 * Contrato CRUD comun de la capa de acceso a datos (patron Repository).
 *
 * @param <T>  tipo de la entidad
 * @param <ID> tipo de su identificador
 */
public interface Repository<T, ID> {
    T create(T entity);

    /** Devuelve la entidad o null si no existe. */
    T findById(ID id);

    List<T> findAll();

    /** Devuelve la entidad actualizada o null si no existe. */
    T update(ID id, T entity);

    /** Devuelve true si se elimino alguna fila. */
    boolean delete(ID id);
}
