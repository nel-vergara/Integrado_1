package com.medina.fragrances.fragrance_app.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PrecioOfertaTest {

    @Test
    void decantDe10mlAplicaFactor() {
        assertEquals(85.50, PrecioOferta.buscar("val-uomo-10").orElseThrow().precio(), 0.001);
    }

    @Test
    void decantDe3mlAplicaFactor() {
        assertEquals(13.00, PrecioOferta.buscar("jpg-male-3").orElseThrow().precio(), 0.001);
    }

    @Test
    void sinTamanoEquivaleA5ml() {
        assertEquals(60.00, PrecioOferta.buscar("9pm").orElseThrow().precio(), 0.001);
    }

    @Test
    void destacadoDePortadaNoSeConfundeConIdDeBaseDeDatos() {
        assertEquals(450.00, PrecioOferta.buscar("home-1").orElseThrow().precio(), 0.001);
    }

    @Test
    void articuloDesconocidoSeRechaza() {
        assertTrue(PrecioOferta.buscar("inventado-5").isEmpty());
        assertTrue(PrecioOferta.buscar("val-uomo-50").isEmpty());
        assertTrue(PrecioOferta.buscar(null).isEmpty());
    }
}
