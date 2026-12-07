package com.medina.fragrances.fragrance_app.controller;

import com.medina.fragrances.fragrance_app.model.Pedido;
import com.medina.fragrances.fragrance_app.model.Usuario;
import com.medina.fragrances.fragrance_app.service.PedidoService;
import com.medina.fragrances.fragrance_app.service.CheckoutService;
import com.medina.fragrances.fragrance_app.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
public class CheckoutController {

    private final PedidoService pedidoService;
    private final CheckoutService checkoutService;
    private final UsuarioService usuarioService;

    public CheckoutController(PedidoService pedidoService,
                              CheckoutService checkoutService,
                              UsuarioService usuarioService) {
        this.pedidoService = pedidoService;
        this.checkoutService = checkoutService;
        this.usuarioService = usuarioService;
    }

    @GetMapping({"/checkout", "/checkout.html"})
    public String checkout(HttpSession session, Model model) {
        Optional<Usuario> usuario = obtenerUsuarioSesion(session);
        if (usuario.isEmpty()) {
            return "redirect:/login?redirect=/checkout";
        }

        model.addAttribute("nombreUsuario", usuario.get().getNombre());
        model.addAttribute("usuario", usuario.get());
        return "checkout";
    }

    @PostMapping("/checkout/procesar")
    public String procesarCompra(@RequestParam(name = "itemId", required = false) String[] itemIds,
                                 @RequestParam(name = "cantidad", required = false) Integer[] cantidades,
                                 @RequestParam String metodoPago,
                                 @RequestParam String metodoEntrega,
                                 @RequestParam String direccionEntrega,
                                 @RequestParam String telefonoContacto,
                                 @RequestParam(required = false) String referencia,
                                 @RequestParam(required = false) String notas,
                                 HttpSession session,
                                 Model model) {
        Optional<Usuario> usuarioOpt = obtenerUsuarioSesion(session);
        if (usuarioOpt.isEmpty()) {
            return "redirect:/login?redirect=/checkout";
        }
        Usuario usuario = usuarioOpt.get();

        // Se usan arreglos para que Spring no divida valores que contienen comas
        List<CheckoutService.Linea> lineas = new ArrayList<>();
        if (itemIds != null && cantidades != null && itemIds.length == cantidades.length) {
            for (int i = 0; i < itemIds.length; i++) {
                lineas.add(new CheckoutService.Linea(itemIds[i], cantidades[i] == null ? 0 : cantidades[i]));
            }
        }

        List<Pedido> pedidosCreados;
        try {
            pedidosCreados = checkoutService.procesar(usuario, lineas, new CheckoutService.DatosEntrega(
                    recortar(metodoPago, 50), recortar(metodoEntrega, 50), recortar(direccionEntrega, 200),
                    recortar(telefonoContacto, 20), recortar(construirNotas(referencia, notas), 500)));
        } catch (IllegalArgumentException ex) {
            model.addAttribute("nombreUsuario", usuario.getNombre());
            model.addAttribute("usuario", usuario);
            model.addAttribute("errorCheckout", ex.getMessage());
            return "checkout";
        }

        double total = pedidosCreados.stream().mapToDouble(Pedido::getTotal).sum();

        model.addAttribute("nombreUsuario", usuario.getNombre());
        model.addAttribute("pedidos", pedidosCreados);
        model.addAttribute("totalCompra", total);
        model.addAttribute("metodoPago", metodoPago);
        model.addAttribute("metodoEntrega", metodoEntrega);
        return "checkout-exito";
    }

    private String recortar(String valor, int maximo) {
        return valor.length() <= maximo ? valor : valor.substring(0, maximo);
    }

    private Optional<Usuario> obtenerUsuarioSesion(HttpSession session) {
        Object usuarioId = session.getAttribute("usuarioId");
        if (usuarioId instanceof Integer id) {
            return usuarioService.buscarPorId(id);
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated() && !"anonymousUser".equals(authentication.getName())) {
            return usuarioService.buscarPorEmail(authentication.getName());
        }

        return Optional.empty();
    }

    private String construirNotas(String referencia, String notas) {
        StringBuilder builder = new StringBuilder();
        if (referencia != null && !referencia.isBlank()) {
            builder.append("Referencia: ").append(referencia.trim());
        }
        if (notas != null && !notas.isBlank()) {
            if (!builder.isEmpty()) {
                builder.append(" | ");
            }
            builder.append(notas.trim());
        }
        return builder.toString();
    }
}
