package com.sportzone.dao;

import com.sportzone.modelo.Producto;

import java.util.List;
import java.util.Optional;

/** Operaciones de persistencia sobre la tabla {@code productos} (CRUD). */
public interface ProductoDao {

    /**
     * Inserta un producto nuevo.
     *
     * @return el identificador generado por la base de datos
     */
    int insertar(Producto producto);

    /** Consulta un producto por su identificador. */
    Optional<Producto> buscarPorId(int idProducto);

    /** Consulta todos los productos, ordenados por identificador. */
    List<Producto> listarTodos();

    /** Consulta los productos cuyo nombre o marca contienen el texto indicado. */
    List<Producto> buscarPorNombreOMarca(String texto);

    /**
     * Actualiza todos los campos editables de un producto existente.
     *
     * @return {@code true} si el producto existía y fue actualizado
     */
    boolean actualizar(Producto producto);

    /**
     * Elimina un producto.
     *
     * @return {@code true} si el producto existía y fue eliminado
     */
    boolean eliminar(int idProducto);
}
