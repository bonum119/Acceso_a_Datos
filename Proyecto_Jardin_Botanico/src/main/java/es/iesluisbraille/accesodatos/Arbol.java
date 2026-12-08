package es.iesluisbraille.accesodatos;

import java.util.Locale;
import java.util.Objects;

/**
 * Modelo de dominio de un árbol del jardín botánico.
 *
 * <p>Reutiliza los mismos campos y constructor que el modelo del proyecto para
 * poder construir objetos {@code Arbol} a partir de las filas de la tabla
 * {@code arbol}.</p>
 */
public final class Arbol {

    private final int id;
    private final String nombre;
    private final String especie;
    private final int edad;
    private final double altura;

    public Arbol(int id, String nombre, String especie, int edad, double altura) {
        this.id = id;
        this.nombre = Objects.requireNonNull(nombre, "nombre");
        this.especie = Objects.requireNonNull(especie, "especie");
        this.edad = edad;
        this.altura = altura;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public int getEdad() {
        return edad;
    }

    public double getAltura() {
        return altura;
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "Árbol [ID=%d, nombre=%s, especie=%s, edad=%d años, altura=%.2f m]",
                id, nombre, especie, edad, altura);
    }
}
