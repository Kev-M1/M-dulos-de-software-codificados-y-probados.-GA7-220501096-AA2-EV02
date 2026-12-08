package com.sportzone.filtro;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Fuerza UTF-8 en todas las solicitudes y respuestas para que las tildes y la
 * letra ñ viajen bien en los formularios (método POST).
 */
@WebFilter(filterName = "FiltroCodificacion", urlPatterns = "/*")
public class FiltroCodificacion implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        solicitud.setCharacterEncoding(StandardCharsets.UTF_8.name());
        respuesta.setCharacterEncoding(StandardCharsets.UTF_8.name());
        cadena.doFilter(solicitud, respuesta);
    }
}
