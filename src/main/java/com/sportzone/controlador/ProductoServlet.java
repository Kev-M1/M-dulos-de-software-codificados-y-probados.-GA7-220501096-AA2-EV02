package com.sportzone.controlador;

import com.sportzone.dao.CategoriaDaoJdbc;
import com.sportzone.dao.ProductoDaoJdbc;
import com.sportzone.excepcion.AccesoDatosException;
import com.sportzone.modelo.Producto;
import com.sportzone.servicio.ProductoServicio;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Controlador del módulo de productos. Recibe las solicitudes del navegador,
 * invoca al servicio y entrega el resultado a una página JSP.
 *
 * <ul>
 *   <li><b>GET</b> (consultas, no modifican datos): listar, buscar, detalle, formularios y confirmación.</li>
 *   <li><b>POST</b> (modifican datos): guardar (insertar o actualizar), cambiar estado y eliminar.</li>
 * </ul>
 * Después de cada POST exitoso se redirige (patrón Post/Redirect/Get) para que al recargar
 * la página el navegador no repita la operación.
 */
@WebServlet(name = "ProductoServlet", urlPatterns = "/productos")
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // Parámetros de la solicitud
    private static final String PARAM_ACCION = "accion";
    private static final String PARAM_ID = "id";
    private static final String PARAM_BUSQUEDA = "q";

    // Acciones por GET
    private static final String ACCION_LISTAR = "listar";
    private static final String ACCION_NUEVO = "nuevo";
    private static final String ACCION_EDITAR = "editar";
    private static final String ACCION_DETALLE = "detalle";
    private static final String ACCION_CONFIRMAR_ELIMINAR = "confirmarEliminar";

    // Acciones por POST
    private static final String ACCION_GUARDAR = "guardar";
    private static final String ACCION_CAMBIAR_ESTADO = "cambiarEstado";
    private static final String ACCION_ELIMINAR = "eliminar";

    // Vistas (JSP dentro de WEB-INF: solo se alcanzan a través de este servlet)
    private static final String VISTA_LISTA = "/WEB-INF/vistas/productos/lista.jsp";
    private static final String VISTA_FORMULARIO = "/WEB-INF/vistas/productos/formulario.jsp";
    private static final String VISTA_DETALLE = "/WEB-INF/vistas/productos/detalle.jsp";
    private static final String VISTA_CONFIRMAR_ELIMINAR = "/WEB-INF/vistas/productos/confirmar-eliminacion.jsp";

    // Mensajes "flash": se guardan en la sesión, sobreviven a la redirección y se muestran una sola vez
    private static final String FLASH_TEXTO = "flashTexto";
    private static final String FLASH_TIPO = "flashTipo";
    private static final String TIPO_EXITO = "exito";
    private static final String TIPO_ERROR = "error";

    private static final String PATRON_PRECIO = "\\d{1,8}([.,]\\d{1,2})?";

    private transient ProductoServicio productoServicio;

    @Override
    public void init() {
        productoServicio = new ProductoServicio(new ProductoDaoJdbc(), new CategoriaDaoJdbc());
    }

    // ------------------------------------------------------------------
    // GET: consultas
    // ------------------------------------------------------------------

    @Override
    protected void doGet(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(solicitud, ACCION_LISTAR);
        switch (accion) {
            case ACCION_LISTAR -> listar(solicitud, respuesta);
            case ACCION_NUEVO -> mostrarFormularioNuevo(solicitud, respuesta);
            case ACCION_EDITAR -> mostrarFormularioEdicion(solicitud, respuesta);
            case ACCION_DETALLE -> mostrarDetalle(solicitud, respuesta);
            case ACCION_CONFIRMAR_ELIMINAR -> mostrarConfirmacionEliminar(solicitud, respuesta);
            default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "La acción solicitada no es válida.");
        }
    }

    private void listar(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String termino = leerTexto(solicitud, PARAM_BUSQUEDA);
        List<Producto> productos = termino.isEmpty()
                ? productoServicio.listar()
                : productoServicio.buscar(termino);

        solicitud.setAttribute("productos", productos);
        solicitud.setAttribute("termino", termino);
        trasladarMensajeFlash(solicitud);
        despachar(solicitud, respuesta, VISTA_LISTA);
    }

    private void mostrarFormularioNuevo(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        mostrarFormulario(solicitud, respuesta, new Producto(), false);
    }

    private void mostrarFormularioEdicion(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Optional<Producto> producto = buscarProductoDeLaSolicitud(solicitud, respuesta);
        if (producto.isPresent()) {
            mostrarFormulario(solicitud, respuesta, producto.get(), true);
        }
    }

    private void mostrarDetalle(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Optional<Producto> producto = buscarProductoDeLaSolicitud(solicitud, respuesta);
        if (producto.isPresent()) {
            solicitud.setAttribute("producto", producto.get());
            despachar(solicitud, respuesta, VISTA_DETALLE);
        }
    }

    private void mostrarConfirmacionEliminar(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        Optional<Producto> producto = buscarProductoDeLaSolicitud(solicitud, respuesta);
        if (producto.isPresent()) {
            solicitud.setAttribute("producto", producto.get());
            despachar(solicitud, respuesta, VISTA_CONFIRMAR_ELIMINAR);
        }
    }

    // ------------------------------------------------------------------
    // POST: operaciones que modifican datos
    // ------------------------------------------------------------------

    @Override
    protected void doPost(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        String accion = obtenerAccion(solicitud, "");
        switch (accion) {
            case ACCION_GUARDAR -> guardar(solicitud, respuesta);
            case ACCION_CAMBIAR_ESTADO -> cambiarEstado(solicitud, respuesta);
            case ACCION_ELIMINAR -> eliminar(solicitud, respuesta);
            default -> respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "La acción solicitada no es válida.");
        }
    }

    /** Inserta un producto nuevo o actualiza uno existente, según venga o no el campo oculto idProducto. */
    private void guardar(HttpServletRequest solicitud, HttpServletResponse respuesta)
            throws ServletException, IOException {
        List<String> errores = new ArrayList<>();
        Producto producto = construirProducto(solicitud, errores);
        boolean esEdicion = producto.getIdProducto() > 0;

        // Primero se revisa el formato de lo digitado; si está bien, se revisan las reglas de negocio.
        if (errores.isEmpty()) {
            errores.addAll(productoServicio.obtenerErrores(producto));
        }

        if (errores.isEmpty()) {
            try {
                if (esEdicion) {
                    if (productoServicio.actualizar(producto)) {
                        guardarMensajeFlash(solicitud, TIPO_EXITO, "Producto actualizado correctamente.");
                    } else {
                        guardarMensajeFlash(solicitud, TIPO_ERROR, "No se actualizó nada: el producto ya no existe.");
                    }
                } else {
                    int idGenerado = productoServicio.registrar(producto);
                    guardarMensajeFlash(solicitud, TIPO_EXITO, "Producto registrado correctamente con el ID " + idGenerado + ".");
                }
                respuesta.sendRedirect(solicitud.getContextPath() + "/productos");
                return;
            } catch (IllegalArgumentException e) {
                errores.add(e.getMessage());
            }
        }

        // Hay errores: se vuelve a mostrar el formulario con lo que escribió el usuario.
        solicitud.setAttribute("errores", errores);
        mostrarFormulario(solicitud, respuesta, producto, esEdicion);
    }

    /** Activa o desactiva un producto sin borrarlo (alternativa segura a eliminar). */
    private void cambiarEstado(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        Optional<Producto> encontrado = buscarProductoDeLaSolicitud(solicitud, respuesta);
        if (encontrado.isEmpty()) {
            return;
        }
        Producto producto = encontrado.get();
        producto.setActivo(!producto.isActivo());
        productoServicio.actualizar(producto);

        String estado = producto.isActivo() ? "activado" : "desactivado";
        guardarMensajeFlash(solicitud, TIPO_EXITO, "Producto " + estado + " correctamente.");
        respuesta.sendRedirect(solicitud.getContextPath() + "/productos");
    }

    private void eliminar(HttpServletRequest solicitud, HttpServletResponse respuesta) throws IOException {
        OptionalInt id = leerId(solicitud);
        if (id.isEmpty()) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del producto no es válido.");
            return;
        }

        try {
            if (productoServicio.eliminar(id.getAsInt())) {
                guardarMensajeFlash(solicitud, TIPO_EXITO, "Producto eliminado correctamente.");
            } else {
                guardarMensajeFlash(solicitud, TIPO_ERROR, "No se eliminó nada: el producto ya no existe.");
            }
        } catch (AccesoDatosException e) {
            if (!e.esViolacionIntegridad()) {
                throw e;
            }
            guardarMensajeFlash(solicitud, TIPO_ERROR,
                    "No se puede eliminar: el producto ya aparece en pedidos. Puede desactivarlo en su lugar.");
        }
        respuesta.sendRedirect(solicitud.getContextPath() + "/productos");
    }

    // ------------------------------------------------------------------
    // Apoyo: lectura de parámetros
    // ------------------------------------------------------------------

    private String obtenerAccion(HttpServletRequest solicitud, String valorPorDefecto) {
        String accion = leerTexto(solicitud, PARAM_ACCION);
        return accion.isEmpty() ? valorPorDefecto : accion;
    }

    /** Devuelve el parámetro sin espacios en los extremos, o cadena vacía si no vino. */
    private String leerTexto(HttpServletRequest solicitud, String nombre) {
        String valor = solicitud.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private OptionalInt leerId(HttpServletRequest solicitud) {
        return leerId(solicitud, PARAM_ID);
    }

    /** Lee un identificador positivo; devuelve vacío si falta, no es número o no es mayor que cero. */
    private OptionalInt leerId(HttpServletRequest solicitud, String nombreParametro) {
        try {
            int id = Integer.parseInt(leerTexto(solicitud, nombreParametro));
            return id > 0 ? OptionalInt.of(id) : OptionalInt.empty();
        } catch (NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    /**
     * Busca el producto indicado en el parámetro "id". Si el identificador no es válido
     * responde 400, y si el producto no existe responde 404 (en ambos casos devuelve vacío).
     */
    private Optional<Producto> buscarProductoDeLaSolicitud(HttpServletRequest solicitud,
                                                            HttpServletResponse respuesta) throws IOException {
        OptionalInt id = leerId(solicitud);
        if (id.isEmpty()) {
            respuesta.sendError(HttpServletResponse.SC_BAD_REQUEST, "El identificador del producto no es válido.");
            return Optional.empty();
        }
        Optional<Producto> producto = productoServicio.consultarPorId(id.getAsInt());
        if (producto.isEmpty()) {
            respuesta.sendError(HttpServletResponse.SC_NOT_FOUND, "No existe el producto solicitado.");
        }
        return producto;
    }

    /** Arma un Producto con los campos del formulario; los datos mal escritos se anotan en "errores". */
    private Producto construirProducto(HttpServletRequest solicitud, List<String> errores) {
        Producto producto = new Producto();

        String textoId = leerTexto(solicitud, "idProducto");
        if (!textoId.isEmpty()) {
            OptionalInt id = leerId(solicitud, "idProducto");
            if (id.isPresent()) {
                producto.setIdProducto(id.getAsInt());
            } else {
                errores.add("El identificador del producto no es válido.");
            }
        }

        producto.setIdCategoria(leerEntero(solicitud, "idCategoria", "categoría", errores));
        producto.setNombre(leerTexto(solicitud, "nombre"));
        producto.setDescripcion(leerTexto(solicitud, "descripcion"));
        producto.setMarca(leerTexto(solicitud, "marca"));
        producto.setPrecio(leerPrecio(solicitud, errores));
        producto.setStock(leerEntero(solicitud, "stock", "stock", errores));
        producto.setImagenUrl(leerTexto(solicitud, "imagenUrl"));
        producto.setActivo(solicitud.getParameter("activo") != null); // una casilla solo viaja si está marcada
        return producto;
    }

    private int leerEntero(HttpServletRequest solicitud, String nombreParametro, String etiqueta,
                           List<String> errores) {
        String texto = leerTexto(solicitud, nombreParametro);
        if (texto.isEmpty()) {
            errores.add("Campo obligatorio: " + etiqueta + ".");
            return 0;
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            errores.add("Campo " + etiqueta + ": debe ser un número entero.");
            return 0;
        }
    }

    private BigDecimal leerPrecio(HttpServletRequest solicitud, List<String> errores) {
        String texto = leerTexto(solicitud, "precio");
        if (texto.isEmpty()) {
            errores.add("Campo obligatorio: precio.");
            return null;
        }
        if (!texto.matches(PATRON_PRECIO)) {
            errores.add("El precio no es válido. Use solo dígitos y, si lo necesita, hasta 2 decimales (ej. 89900 o 89900.50).");
            return null;
        }
        return new BigDecimal(texto.replace(',', '.'));
    }

    // ------------------------------------------------------------------
    // Apoyo: vistas y mensajes flash
    // ------------------------------------------------------------------

    private void mostrarFormulario(HttpServletRequest solicitud, HttpServletResponse respuesta,
                                   Producto producto, boolean esEdicion) throws ServletException, IOException {
        solicitud.setAttribute("producto", producto);
        solicitud.setAttribute("esEdicion", esEdicion);
        solicitud.setAttribute("categorias", productoServicio.listarCategorias());
        despachar(solicitud, respuesta, VISTA_FORMULARIO);
    }

    private void despachar(HttpServletRequest solicitud, HttpServletResponse respuesta, String vista)
            throws ServletException, IOException {
        solicitud.getRequestDispatcher(vista).forward(solicitud, respuesta);
    }

    private void guardarMensajeFlash(HttpServletRequest solicitud, String tipo, String texto) {
        HttpSession sesion = solicitud.getSession();
        sesion.setAttribute(FLASH_TIPO, tipo);
        sesion.setAttribute(FLASH_TEXTO, texto);
    }

    /** Pasa el mensaje flash de la sesión a la solicitud actual y lo borra de la sesión. */
    private void trasladarMensajeFlash(HttpServletRequest solicitud) {
        HttpSession sesion = solicitud.getSession(false);
        if (sesion == null || sesion.getAttribute(FLASH_TEXTO) == null) {
            return;
        }
        solicitud.setAttribute("mensaje", sesion.getAttribute(FLASH_TEXTO));
        solicitud.setAttribute("tipoMensaje", sesion.getAttribute(FLASH_TIPO));
        sesion.removeAttribute(FLASH_TEXTO);
        sesion.removeAttribute(FLASH_TIPO);
    }
}
