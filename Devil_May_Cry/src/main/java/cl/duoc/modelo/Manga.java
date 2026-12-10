package cl.duoc.modelo;

import cl.duoc.excepcion.RegistroException;
import java.util.List;

public class Manga extends Producto {

    private static final List<String> IDIOMAS_PERMITIDOS = List.of(
            "español", "ingles", "japones"
    );

    private int cantidadTomos;
    private String idioma;

    public Manga(String codigo, String nombre, String editorialOFabricante,
                 double precioBase, Proveedor proveedor,
                 int cantidadTomos, String idioma) throws RegistroException {
        // super() llama a setCodigo(), que ejecutará la validación sobrescrita abajo
        super(codigo, nombre, editorialOFabricante, precioBase, proveedor);
        setCantidadTomos(cantidadTomos);
        setIdioma(idioma);
    }

    // Sobrescribe setCodigo de Producto para exigir el formato MG-0001 desde el constructor
    @Override
    public void setCodigo(String codigo) throws RegistroException {
        super.setCodigo(codigo); // Valida no vacío y normaliza (trim + toUpperCase)
        if (!getCodigo().matches("^MG-\\d{4}$")) {
            throw new RegistroException("El código de un manga debe tener el formato MG-0001 (MG- y cuatro dígitos).");
        }
    }

    // --- GETTERS Y SETTERS PROPIOS  ---

    public int getCantidadTomos() {
        return cantidadTomos;
    }

    public void setCantidadTomos(int cantidadTomos) throws RegistroException {
        if (cantidadTomos < 1 || cantidadTomos > 150) {
            throw new RegistroException("La cantidad de tomos debe estar entre 1 y 150.");
        }
        this.cantidadTomos = cantidadTomos;
    }

    public String getIdioma() {
        return idioma;
    }

    public void setIdioma(String idioma) throws RegistroException {
        if (idioma == null || idioma.trim().isEmpty()) {
            throw new RegistroException("El idioma es obligatorio. Opciones válidas: español, ingles o japones.");
        }
        String limpio = idioma.trim().toLowerCase();
        if (!IDIOMAS_PERMITIDOS.contains(limpio)) {
            throw new RegistroException("Idioma no válido. Debe elegir entre: español, ingles o japones.");
        }
        this.idioma = limpio;
    }

    // --- MÉTODOS DE PRODUCTO Y ETIQUETABLE ---

    @Override
    public String getTipo() {
        return "Manga";
    }

    @Override
    public double calcularPrecioFinal() {
        double subtotal = getPrecioBase() * cantidadTomos;
        if (idioma.equals("ingles") || idioma.equals("japones")) {
            return subtotal * 1.20;
        }
        return subtotal;
    }

    @Override
    public String generarEtiqueta() {
        return cantidadTomos + " tomos, " + idioma;
    }
}
