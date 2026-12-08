package com.sportzone.excepcion;

import java.sql.SQLException;

/**
 * Excepción de la capa de acceso a datos. Envuelve los errores de JDBC
 * ({@link SQLException}) para que las capas superiores no dependan de ellos.
 */
public class AccesoDatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Prefijo del SQLSTATE estándar para violaciones de integridad (clave foránea, único, etc.). */
    private static final String PREFIJO_SQLSTATE_INTEGRIDAD = "23";

    public AccesoDatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    /**
     * Indica si el error se debe a una restricción de integridad, por ejemplo
     * intentar eliminar un producto que ya aparece en un pedido.
     */
    public boolean esViolacionIntegridad() {
        Throwable causa = getCause();
        if (causa instanceof SQLException) {
            String estadoSql = ((SQLException) causa).getSQLState();
            return estadoSql != null && estadoSql.startsWith(PREFIJO_SQLSTATE_INTEGRIDAD);
        }
        return false;
    }
}
