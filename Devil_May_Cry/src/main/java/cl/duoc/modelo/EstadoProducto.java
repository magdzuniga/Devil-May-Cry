package cl.duoc.modelo;

// enum, usado para restringir los valores posibles a una lista cerrada y ordenada
public enum EstadoProducto {

    // Cada constante guarda un texto para luego ser mostrado en la interfaz
    SOLICITADO("Solicitado"),
    EN_TRANSITO("En tránsito"),
    EN_TIENDA("En tienda"),
    VENDIDO("Vendido");

    private final String descripcion;

    EstadoProducto(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    // Metodo útil al leer desde MySQL: convierte el texto guardado en la BD de vuelta al enum.
    public static EstadoProducto desdeTexto(String texto) {
        if (texto == null) return SOLICITADO;
        for (EstadoProducto estado : values()) {
            // Compara tanto con el nombre de la constante ("EN_TRANSITO") como con su descripción ("En tránsito").
            if (estado.name().equalsIgnoreCase(texto.trim()) ||
                    estado.descripcion.equalsIgnoreCase(texto.trim())) {
                return estado;
            }
        }
        return SOLICITADO;
    }

    //Sobreescrito el toString para mostrar por ejemplo: "En transito" en vez de "EN_TRANSITO"
    @Override
    public String toString() {
        return descripcion;
    }
}
