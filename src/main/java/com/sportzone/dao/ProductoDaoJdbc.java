package com.sportzone.dao;

import com.sportzone.config.ConexionBd;
import com.sportzone.excepcion.AccesoDatosException;
import com.sportzone.modelo.Producto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación de {@link ProductoDao} con JDBC puro y sentencias preparadas. */
public class ProductoDaoJdbc implements ProductoDao {

    private static final String SQL_CONSULTA_BASE =
            "SELECT p.id_producto, p.id_categoria, c.nombre AS nombre_categoria, p.nombre, "
            + "p.descripcion, p.marca, p.precio, p.stock, p.imagen_url, p.activo "
            + "FROM productos p INNER JOIN categorias c ON c.id_categoria = p.id_categoria ";

    private static final String SQL_INSERTAR =
            "INSERT INTO productos (id_categoria, nombre, descripcion, marca, precio, stock, imagen_url, activo) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_BUSCAR_POR_ID = SQL_CONSULTA_BASE + "WHERE p.id_producto = ?";

    private static final String SQL_LISTAR_TODOS = SQL_CONSULTA_BASE + "ORDER BY p.id_producto";

    private static final String SQL_BUSCAR_POR_TEXTO =
            SQL_CONSULTA_BASE + "WHERE p.nombre LIKE ? OR p.marca LIKE ? ORDER BY p.id_producto";

    private static final String SQL_ACTUALIZAR =
            "UPDATE productos SET id_categoria = ?, nombre = ?, descripcion = ?, marca = ?, "
            + "precio = ?, stock = ?, imagen_url = ?, activo = ? WHERE id_producto = ?";

    private static final String SQL_ELIMINAR = "DELETE FROM productos WHERE id_producto = ?";

    @Override
    public int insertar(Producto producto) {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {

            asignarCamposEditables(sentencia, producto);
            sentencia.executeUpdate();

            try (ResultSet clavesGeneradas = sentencia.getGeneratedKeys()) {
                if (clavesGeneradas.next()) {
                    int idGenerado = clavesGeneradas.getInt(1);
                    producto.setIdProducto(idGenerado);
                    return idGenerado;
                }
            }
            throw new AccesoDatosException("El producto se insertó pero no se obtuvo su identificador.", null);
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al insertar el producto.", e);
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {

            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return Optional.of(mapearProducto(resultado));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al consultar el producto con id " + idProducto + ".", e);
        }
    }

    @Override
    public List<Producto> listarTodos() {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS);
             ResultSet resultado = sentencia.executeQuery()) {

            return mapearLista(resultado);
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar los productos.", e);
        }
    }

    @Override
    public List<Producto> buscarPorNombreOMarca(String texto) {
        String patron = "%" + texto + "%";
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_TEXTO)) {

            sentencia.setString(1, patron);
            sentencia.setString(2, patron);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return mapearLista(resultado);
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar productos por \"" + texto + "\".", e);
        }
    }

    @Override
    public boolean actualizar(Producto producto) {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {

            asignarCamposEditables(sentencia, producto);
            sentencia.setInt(9, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar el producto con id " + producto.getIdProducto() + ".", e);
        }
    }

    @Override
    public boolean eliminar(int idProducto) {
        try (Connection conexion = ConexionBd.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {

            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new AccesoDatosException("Error al eliminar el producto con id " + idProducto + ".", e);
        }
    }

    /** Asigna los parámetros 1 a 8, comunes al INSERT y al UPDATE. */
    private void asignarCamposEditables(PreparedStatement sentencia, Producto producto) throws SQLException {
        sentencia.setInt(1, producto.getIdCategoria());
        sentencia.setString(2, producto.getNombre());
        asignarTextoOpcional(sentencia, 3, producto.getDescripcion());
        sentencia.setString(4, producto.getMarca());
        sentencia.setBigDecimal(5, producto.getPrecio());
        sentencia.setInt(6, producto.getStock());
        asignarTextoOpcional(sentencia, 7, producto.getImagenUrl());
        sentencia.setBoolean(8, producto.isActivo());
    }

    /** Guarda NULL en la base de datos cuando el texto es nulo o está vacío. */
    private void asignarTextoOpcional(PreparedStatement sentencia, int posicion, String texto) throws SQLException {
        if (texto == null || texto.isBlank()) {
            sentencia.setNull(posicion, Types.VARCHAR);
        } else {
            sentencia.setString(posicion, texto);
        }
    }

    private List<Producto> mapearLista(ResultSet resultado) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        while (resultado.next()) {
            productos.add(mapearProducto(resultado));
        }
        return productos;
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setIdCategoria(resultado.getInt("id_categoria"));
        producto.setNombreCategoria(resultado.getString("nombre_categoria"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setDescripcion(resultado.getString("descripcion"));
        producto.setMarca(resultado.getString("marca"));
        producto.setPrecio(resultado.getBigDecimal("precio"));
        producto.setStock(resultado.getInt("stock"));
        producto.setImagenUrl(resultado.getString("imagen_url"));
        producto.setActivo(resultado.getBoolean("activo"));
        return producto;
    }
}
