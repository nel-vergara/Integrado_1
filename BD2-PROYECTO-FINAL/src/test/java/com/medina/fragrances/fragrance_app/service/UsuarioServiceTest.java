package com.medina.fragrances.fragrance_app.service;

import com.medina.fragrances.fragrance_app.dao.UsuarioDao;
import com.medina.fragrances.fragrance_app.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioDao usuarioDao;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private UsuarioService service;

    @BeforeEach
    void preparar() {
        service = new UsuarioService(usuarioDao, encoder);
    }

    @Test
    void registrarCifraLaContrasenaYAsignaRolCliente() {
        when(usuarioDao.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        Usuario usuario = new Usuario();
        usuario.setPassword("secreta123");
        usuario.setRol("");

        Usuario guardado = service.registrar(usuario);

        assertNotEquals("secreta123", guardado.getPassword());
        assertTrue(encoder.matches("secreta123", guardado.getPassword()));
        assertEquals("CLIENTE", guardado.getRol());
    }
}
