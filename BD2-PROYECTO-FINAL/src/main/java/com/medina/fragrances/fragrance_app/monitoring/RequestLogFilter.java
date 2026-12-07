package com.medina.fragrances.fragrance_app.monitoring;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/** Asigna un requestId a cada peticion y registra metodo, ruta, estado y duracion. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestLogFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLogFilter.class);

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri.startsWith("/css/") || uri.startsWith("/img/") || uri.startsWith("/main/")
                || uri.startsWith("/actuator/health");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put("requestId", requestId);
        response.setHeader("X-Request-Id", requestId);
        long inicio = System.currentTimeMillis();
        boolean completado = false;
        try {
            chain.doFilter(request, response);
            completado = true;
        } finally {
            int estado = completado ? response.getStatus() : 500;
            long ms = System.currentTimeMillis() - inicio;
            // No se registran parametros ni cuerpos: pueden contener datos personales
            if (estado >= 500) {
                log.error("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), estado, ms);
            } else if (estado >= 400 || ms > 2000) {
                log.warn("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), estado, ms);
            } else {
                log.info("{} {} -> {} ({} ms)", request.getMethod(), request.getRequestURI(), estado, ms);
            }
            MDC.remove("requestId");
        }
    }
}
