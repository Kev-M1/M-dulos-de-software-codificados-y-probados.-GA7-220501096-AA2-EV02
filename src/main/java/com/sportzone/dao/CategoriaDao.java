package com.sportzone.dao;

import com.sportzone.modelo.Categoria;

import java.util.List;
import java.util.Optional;

/** Consultas sobre la tabla {@code categorias}, necesarias para clasificar los productos. */
public interface CategoriaDao {

    /** Consulta todas las categorías, ordenadas por identificador. */
    List<Categoria> listarTodas();

    /** Consulta una categoría por su identificador. */
    Optional<Categoria> buscarPorId(int idCategoria);
}
