package com.medina.fragrances.fragrance_app.service;

import com.medina.fragrances.fragrance_app.dao.PedidoDao;
import com.medina.fragrances.fragrance_app.dao.ProductoDao;
import com.medina.fragrances.fragrance_app.model.Pedido;
import com.medina.fragrances.fragrance_app.model.Producto;
import com.medina.fragrances.fragrance_app.model.Usuario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CheckoutService {

    private static final Logger log = LoggerFactory.getLogger(CheckoutService.class);

    public record Linea(String itemId, int cantidad) { }

    public record DatosEntrega(String metodoPago, String metodoEntrega, String direccion,
                               String telefono, String notas) { }

    private final PedidoDao pedidoDao;
    private final ProductoDao productoDao;

    public CheckoutService(PedidoDao pedidoDao, ProductoDao productoDao) {
        this.pedidoDao = pedidoDao;
        this.productoDao = productoDao;
    }

    // Todo o nada: si una linea falla se revierte la compra completa
    @Transactional
    public List<Pedido> procesar(Usuario usuario, List<Linea> lineas, DatosEntrega datos) {
        if (lineas == null || lineas.isEmpty()) {
            throw new IllegalArgumentException("Tu carrito esta vacio.");
        }
        List<Pedido> pedidos = new ArrayList<>();
        for (Linea linea : lineas) {
            if (linea.cantidad() < 1 || linea.cantidad() > 100) {
                throw new IllegalArgumentException("Cantidad no valida en el carrito.");
            }
            Producto producto = resolverProducto(linea);
            Pedido pedido = new Pedido();
            pedido.setUsuario(usuario);
            pedido.setProducto(producto);
            pedido.setCantidad(linea.cantidad());
            pedido.setEstado("PENDIENTE");
            pedido.setMetodoPago(datos.metodoPago());
            pedido.setMetodoEntrega(datos.metodoEntrega());
            pedido.setDireccionEntrega(datos.direccion());
            pedido.setTelefonoContacto(datos.telefono());
            pedido.setNotas(datos.notas());
            pedido.setTotal(producto.getPrecio() * linea.cantidad());
            pedidos.add(pedidoDao.save(pedido));
        }
        log.info("Compra registrada usuarioId={} lineas={}", usuario.getId(), pedidos.size());
        return pedidos;
    }

    private Producto resolverProducto(Linea linea) {
        String itemId = linea.itemId();
        if (itemId != null && itemId.matches("\\d{1,9}")) {
            Producto producto = productoDao.findById(Integer.parseInt(itemId))
                    .orElseThrow(() -> new IllegalArgumentException("Un producto ya no existe."));
            int stock = producto.getStock() == null ? 0 : producto.getStock();
            if (linea.cantidad() > stock) {
                log.warn("Stock insuficiente productoId={} pedido={} stock={}",
                        producto.getId(), linea.cantidad(), stock);
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre() + ".");
            }
            producto.setStock(stock - linea.cantidad());
            return productoDao.save(producto);
        }

        PrecioOferta.Oferta oferta = PrecioOferta.buscar(itemId).orElseThrow(() -> {
            log.warn("Articulo no reconocido en checkout");
            return new IllegalArgumentException("Hay un articulo no valido. Vacia el carrito y agregalo de nuevo.");
        });
        Producto producto = productoDao.findFirstByNombreAndCategoria(oferta.nombre(), oferta.categoria())
                .orElseGet(Producto::new);
        producto.setNombre(oferta.nombre());
        producto.setMarca(oferta.marca());
        producto.setCategoria(oferta.categoria());
        producto.setPrecio(oferta.precio());
        producto.setImageUrl(oferta.imagen());
        producto.setStock(0);
        return productoDao.save(producto);
    }
}
