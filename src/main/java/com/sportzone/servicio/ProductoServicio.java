package com.sportzone.servicio;

import com.sportzone.dao.CategoriaDao;
import com.sportzone.dao.ProductoDao;
import com.sportzone.modelo.Categoria;
import com.sportzone.modelo.Producto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del módulo de productos. Valida los datos antes de enviarlos
 * a la base de datos, replicando las restricciones definidas en el script SQL
 * (longitudes, precio mayor que cero, stock no negativo, categoría existente).
 */
public class ProductoServicio {

    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 300;
    private static final int LONGITUD_MAXIMA_MARCA = 50;
    private static final int LONGITUD_MAXIMA_IMAGEN_URL = 255;
    private static final int DECIMALES_MAXIMOS_PRECIO = 2;
    /** Límite de DECIMAL(10,2). */
    private static final BigDecimal PRECIO_MAXIMO = new BigDecimal("99999999.99");

    private final ProductoDao productoDao;
    private final CategoriaDao categoriaDao;

    public ProductoServicio(ProductoDao productoDao, CategoriaDao categoriaDao) {
        this.productoDao = productoDao;
        this.categoriaDao = categoriaDao;
    }

    /**
     * Registra un producto nuevo.
     *
     * @return el identificador asignado al producto
     * @throws IllegalArgumentException si algún dato no cumple las reglas
     */
    public int registrar(Producto producto) {
        validar(producto);
        return productoDao.insertar(producto);
    }

    public Optional<Producto> consultarPorId(int idProducto) {
        return productoDao.buscarPorId(idProducto);
    }

    public List<Producto> listar() {
        return productoDao.listarTodos();
    }

    public List<Producto> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Escriba un texto para buscar.");
        }
        return productoDao.buscarPorNombreOMarca(texto.trim());
    }

    /**
     * Actualiza un producto existente.
     *
     * @return {@code true} si el producto existía y fue actualizado
     * @throws IllegalArgumentException si algún dato no cumple las reglas
     */
    public boolean actualizar(Producto producto) {
        validar(producto);
        return productoDao.actualizar(producto);
    }

    public boolean eliminar(int idProducto) {
        return productoDao.eliminar(idProducto);
    }

    public List<Categoria> listarCategorias() {
        return categoriaDao.listarTodas();
    }

    /**
     * Revisa todas las reglas de negocio y devuelve la lista completa de errores encontrados
     * (vacía si el producto es válido). Permite que un formulario web muestre todos los
     * problemas a la vez, en lugar de uno por envío.
     */
    public List<String> obtenerErrores(Producto producto) {
        List<String> errores = new ArrayList<>();
        if (producto == null) {
            errores.add("El producto no puede ser nulo.");
            return errores;
        }
        agregarSiHayError(errores, errorTextoObligatorio(producto.getNombre(), "nombre", LONGITUD_MAXIMA_NOMBRE));
        agregarSiHayError(errores, errorTextoObligatorio(producto.getMarca(), "marca", LONGITUD_MAXIMA_MARCA));
        agregarSiHayError(errores, errorTextoOpcional(producto.getDescripcion(), "descripción", LONGITUD_MAXIMA_DESCRIPCION));
        agregarSiHayError(errores, errorTextoOpcional(producto.getImagenUrl(), "URL de la imagen", LONGITUD_MAXIMA_IMAGEN_URL));
        agregarSiHayError(errores, errorPrecio(producto.getPrecio()));
        if (producto.getStock() < 0) {
            errores.add("El stock no puede ser negativo.");
        }
        if (categoriaDao.buscarPorId(producto.getIdCategoria()).isEmpty()) {
            errores.add("La categoría " + producto.getIdCategoria() + " no existe.");
        }
        return errores;
    }

    /** Lanza una excepción con el primer error encontrado, si lo hay. */
    private void validar(Producto producto) {
        List<String> errores = obtenerErrores(producto);
        if (!errores.isEmpty()) {
            throw new IllegalArgumentException(errores.get(0));
        }
    }

    private void agregarSiHayError(List<String> errores, String error) {
        if (error != null) {
            errores.add(error);
        }
    }

    private String errorTextoObligatorio(String valor, String campo, int longitudMaxima) {
        if (valor == null || valor.isBlank()) {
            return "Campo obligatorio: " + campo + ".";
        }
        return errorTextoOpcional(valor, campo, longitudMaxima);
    }

    private String errorTextoOpcional(String valor, String campo, int longitudMaxima) {
        if (valor != null && valor.length() > longitudMaxima) {
            return "Campo " + campo + ": máximo " + longitudMaxima + " caracteres.";
        }
        return null;
    }

    private String errorPrecio(BigDecimal precio) {
        if (precio == null || precio.signum() <= 0) {
            return "El precio debe ser mayor que cero.";
        }
        if (precio.stripTrailingZeros().scale() > DECIMALES_MAXIMOS_PRECIO) {
            return "El precio admite máximo " + DECIMALES_MAXIMOS_PRECIO + " decimales.";
        }
        if (precio.compareTo(PRECIO_MAXIMO) > 0) {
            return "El precio supera el valor máximo permitido.";
        }
        return null;
    }
}
