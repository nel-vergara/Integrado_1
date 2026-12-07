package com.medina.fragrances.fragrance_app.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Precios oficiales de los articulos que no salen de la tabla producto
 * (decants y destacados de la portada). El precio del navegador nunca se usa.
 * Si cambias un precio en decants.html o index.html, actualizalo tambien aqui.
 */
public final class PrecioOferta {

    public record Oferta(String nombre, String marca, String categoria, double precio, String imagen) { }

    private record Base(String nombre, String marca, double precio, String imagen) { }

    private static final Map<String, Base> DECANTS = Map.of(
            "val-uomo", new Base("Valentino Uomo Intense", "Valentino", 45, "/img/Valentino Uomo.webp"),
            "jpg-male", new Base("JPG Le Male", "Jean Paul Gaultier", 20, "/img/JEAN PAUL GAULTIER LE MALE.webp"),
            "9pm", new Base("Azzaro 9PM", "Azzaro", 60, "/img/9pm.webp"),
            "khamrah", new Base("Lattafa Khamrah Dukhan", "Lattafa", 75, "/img/khamrah dukhan.webp"),
            "vintage", new Base("Vintage Radio", "Vintage Radio", 55, "/img/Vintage Radio.webp"),
            "asad", new Base("Asad Bourbon", "Lattafa", 65, "/img/Asad Bourbon.webp"),
            "amethyst", new Base("Amethyst", "Amethyst", 50, "/img/Amethyst.webp"),
            "shaheen", new Base("Shaheen Gold", "Shaheen", 60, "/img/Shaheen Gold.webp"));

    private static final Map<String, Base> PORTADA = Map.of(
            "home-1", new Base("Valentino Uomo Intense", "Valentino", 450, "/img/Valentino Uomo.webp"),
            "home-2", new Base("Aroma Premium Collection", "Medina", 420, "/img/CAROLINA HERRERA GOOD GIRL.webp"),
            "home-3", new Base("9PM Night", "Medina", 380, "/img/JEAN PAUL GAULTIER LE MALE.webp"),
            "home-4", new Base("Mystic Essence", "Medina", 400, "/img/Xerjoff Erba Pura.webp"));

    private static final Map<Integer, BigDecimal> FACTOR_ML = Map.of(
            3, new BigDecimal("0.65"), 5, BigDecimal.ONE, 10, new BigDecimal("1.9"));

    private static final Pattern CON_TAMANO = Pattern.compile("^(.+)-(3|5|10)$");

    private PrecioOferta() { }

    public static Optional<Oferta> buscar(String itemId) {
        if (itemId == null) {
            return Optional.empty();
        }
        Base portada = PORTADA.get(itemId);
        if (portada != null) {
            return Optional.of(new Oferta(portada.nombre(), portada.marca(), "Destacado",
                    portada.precio(), portada.imagen()));
        }
        String clave = itemId;
        int ml = 5;
        Matcher m = CON_TAMANO.matcher(itemId);
        if (m.matches()) {
            clave = m.group(1);
            ml = Integer.parseInt(m.group(2));
        }
        Base base = DECANTS.get(clave);
        if (base == null) {
            return Optional.empty();
        }
        double precio = BigDecimal.valueOf(base.precio()).multiply(FACTOR_ML.get(ml))
                .setScale(2, RoundingMode.HALF_UP).doubleValue();
        return Optional.of(new Oferta(base.nombre() + " (" + ml + "ml)", base.marca(), "Decant",
                precio, base.imagen()));
    }
}
