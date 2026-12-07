package com.medina.fragrances.fragrance_app.service;

import com.medina.fragrances.fragrance_app.dao.PedidoDao;
import com.medina.fragrances.fragrance_app.dao.ProductoDao;
import com.medina.fragrances.fragrance_app.model.Pedido;
import com.medina.fragrances.fragrance_app.model.Producto;
import com.medina.fragrances.fragrance_app.model.Usuario;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CheckoutServiceTest {

    @Mock
    private PedidoDao pedidoDao;
    @Mock
    private ProductoDao productoDao;
    @InjectMocks
    private CheckoutService service;

    private final CheckoutService.DatosEntrega datos =
            new CheckoutService.DatosEntrega("Yape / Plin", "Delivery Lima", "Av. Prueba 1", "999888777", "");

    private Producto producto(int stock) {
        Producto p = new Producto();
        p.setId(1);
        p.setNombre("Perfume");
        p.setPrecio(100.0);
        p.setStock(stock);
        return p;
    }

    @Test
    void calculaTotalYDescuentaStock() {
        Producto p = producto(5);
        when(productoDao.findById(1)).thenReturn(Optional.of(p));
        when(productoDao.save(any(Producto.class))).thenAnswer(i -> i.getArgument(0));
        when(pedidoDao.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        List<Pedido> pedidos = service.procesar(new Usuario(), List.of(new CheckoutService.Linea("1", 2)), datos);

        assertEquals(200.0, pedidos.get(0).getTotal(), 0.001);
        assertEquals(3, p.getStock());
    }

    @Test
    void rechazaCompraSinStockSuficiente() {
        when(productoDao.findById(1)).thenReturn(Optional.of(producto(1)));

        assertThrows(IllegalArgumentException.class,
                () -> service.procesar(new Usuario(), List.of(new CheckoutService.Linea("1", 2)), datos));
        verifyNoInteractions(pedidoDao);
    }

    @Test
    void rechazaCantidadCeroONegativa() {
        assertThrows(IllegalArgumentException.class,
                () -> service.procesar(new Usuario(), List.of(new CheckoutService.Linea("1", -3)), datos));
        verifyNoInteractions(pedidoDao, productoDao);
    }

    @Test
    void rechazaCarritoVacio() {
        assertThrows(IllegalArgumentException.class, () -> service.procesar(new Usuario(), List.of(), datos));
    }
}
