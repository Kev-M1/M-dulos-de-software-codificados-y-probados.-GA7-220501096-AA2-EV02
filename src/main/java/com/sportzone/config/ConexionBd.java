package com.sportzone.config;

import com.sportzone.excepcion.AccesoDatosException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Fábrica de conexiones JDBC. Lee la URL, el usuario y la clave del archivo
 * {@code db.properties} para no dejar credenciales escritas en el código.
 */
public final class ConexionBd {

    private static final String ARCHIVO_PROPIEDADES = "db.properties";
    private static final String PROPIEDAD_URL = "db.url";
    private static final String PROPIEDAD_USUARIO = "db.usuario";
    private static final String PROPIEDAD_CLAVE = "db.clave";
    private static final String PROPIEDAD_CONTROLADOR = "db.driver";
    private static final String CONTROLADOR_POR_DEFECTO = "com.mysql.cj.jdbc.Driver";

    private static Properties propiedades;

    private ConexionBd() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Abre una nueva conexión a la base de datos. Quien la reciba debe cerrarla
     * (se recomienda usar try-with-resources).
     */
    public static Connection obtenerConexion() throws SQLException {
        Properties config = obtenerPropiedades();
        return DriverManager.getConnection(
                config.getProperty(PROPIEDAD_URL),
                config.getProperty(PROPIEDAD_USUARIO),
                config.getProperty(PROPIEDAD_CLAVE));
    }

    private static synchronized Properties obtenerPropiedades() {
        if (propiedades == null) {
            propiedades = cargarPropiedades();
        }
        return propiedades;
    }

    private static Properties cargarPropiedades() {
        try (InputStream flujo = ConexionBd.class.getClassLoader().getResourceAsStream(ARCHIVO_PROPIEDADES)) {
            if (flujo == null) {
                throw new AccesoDatosException("No se encontró el archivo " + ARCHIVO_PROPIEDADES
                        + ". Copie db.properties.example como db.properties en src/main/resources "
                        + "y configure sus datos de conexión.", null);
            }
            Properties cargadas = new Properties();
            cargadas.load(flujo);
            registrarControlador(cargadas.getProperty(PROPIEDAD_CONTROLADOR, CONTROLADOR_POR_DEFECTO));
            return cargadas;
        } catch (IOException e) {
            throw new AccesoDatosException("No fue posible leer el archivo " + ARCHIVO_PROPIEDADES, e);
        }
    }

    /**
     * Carga explícitamente el controlador JDBC. En un servidor de aplicaciones como Tomcat,
     * {@link DriverManager} no siempre detecta por sí solo el controlador que está dentro de
     * WEB-INF/lib, y sin este paso aparece el error "No suitable driver found".
     */
    private static void registrarControlador(String nombreClase) {
        try {
            Class.forName(nombreClase, true, ConexionBd.class.getClassLoader());
        } catch (ClassNotFoundException e) {
            throw new AccesoDatosException("No se encontró el controlador JDBC " + nombreClase
                    + ". Verifique que el conector de MySQL esté en WEB-INF/lib (dependencia de Maven).", e);
        }
    }
}
