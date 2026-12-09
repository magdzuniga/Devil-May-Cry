package cl.duoc.modelo;

public interface Etiquetable {

    // esto devuelve el texto resumen que va en la columna "Detalle" (ej. "26 tomos, español").
    String generarEtiqueta();
}
