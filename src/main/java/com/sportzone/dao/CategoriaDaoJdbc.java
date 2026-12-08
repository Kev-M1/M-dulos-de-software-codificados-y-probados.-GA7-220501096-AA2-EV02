package com.sportzone.dao;

import com.sportzone.config.ConexionBd;
import com.sportzone.excepcion.AccesoDatosException;
import com.sportzone.modelo.Categoria;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación de {@link CategoriaDao} con JDBC. */
public class CategoriaDaoJdbc implements CategoriaDao {

    private static final String SQL_LISTAR_TODAS =
            "SELECT id_categoria, nombre, descripcion FROM categorias ORDER BY id_categoria";

    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_categoria, nombre, descripcion FROM categorias WHERE id_categoria = ?";

    @Override
    public List<Categoria> listarTodas() {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODAS);
             ResultSet resultado = sentencia.executeQuery()) {

            List<Categoria> categorias = new ArrayList<>();
            while (resultado.next()) {
                categorias.add(mapearCategoria(resultado));
            }
            return categorias;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar las categorías.", e);
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int idCategoria) {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {

            sentencia.setInt(1, idCategoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapearCategoria(resultado)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al consultar la categoría con id " + idCategoria + ".", e);
        }
    }

    private Categoria mapearCategoria(ResultSet resultado) throws SQLException {
        return new Categoria(
                resultado.getInt("id_categoria"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"));
    }
}
