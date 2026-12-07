package com.medina.fragrances.fragrance_app.controller;

import com.medina.fragrances.fragrance_app.service.ProductoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final ProductoService productoService;

    public CatalogController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // --- PRIMER MÉTODO (DINÁMICO DESDE BASE DE DATOS) ---
    @GetMapping({"/catalogo", "/catalogo.html", "/catalogo-dinamico"})
    public String catalogo(Model model,
                           HttpSession session,
                           @RequestParam(required = false) String categoria,
                           @RequestParam(required = false) String buscar) {

        // Carga productos iniciales si la tabla esta vacia
        productoService.cargarProductosIniciales();

        // Filtrar por busqueda o categoria, si no mostrar todos
        if (buscar != null && !buscar.isBlank()) {
            model.addAttribute("productos", productoService.buscarPorNombre(buscar));
            model.addAttribute("buscar", buscar);
        } else if (categoria != null && !categoria.isBlank()) {
            model.addAttribute("productos", productoService.buscarPorCategoria(categoria));
            model.addAttribute("categoriaActiva", categoria);
        } else {
            model.addAttribute("productos", productoService.listarCatalogo());
        }

        // Pasar nombre de usuario logueado al navbar
        model.addAttribute("nombreUsuario", session.getAttribute("nombreUsuario"));
        
        return "catalogo/catalogo-view"; 
    }

    @GetMapping("/catalogo-estatico")
    public String catalogoEstatico() {
        return "redirect:/catalogo";
    }
}
