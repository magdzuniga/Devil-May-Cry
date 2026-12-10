package cl.duoc.modelo;

import cl.duoc.excepcion.RegistroException;

public class Figura extends Producto {

    private int alturaCm;
    private boolean edicionLimitada;

    // Constructor principal (recibe Boolean para validar que no sea null / obligatorio)
    public Figura(String codigo, String nombre, String editorialOFabricante,
                  double precioBase, Proveedor proveedor,
                  int alturaCm, Boolean edicionLimitada) throws RegistroException {
        super(codigo, nombre, editorialOFabricante, precioBase, proveedor);
        setAlturaCm(alturaCm);
        setEdicionLimitada(edicionLimitada);
    }

    // Constructor alternativo si desde la UI recibes "sí" / "no" como texto (ej. desde JComboBox)
    public Figura(String codigo, String nombre, String editorialOFabricante,
                  double precioBase, Proveedor proveedor,
                  int alturaCm, String edicionLimitadaTexto) throws RegistroException {
        super(codigo, nombre, editorialOFabricante, precioBase, proveedor);
        setAlturaCm(alturaCm);
        setEdicionLimitada(edicionLimitadaTexto);
    }

    // Sobrescribe setCodigo de Producto para exigir el formato FG-0001 desde el constructor
    @Override
    public void setCodigo(String codigo) throws RegistroException {
        super.setCodigo(codigo); // Valida no vacío y normaliza (trim + toUpperCase)
        if (!getCodigo().matches("^FG-\\d{4}$")) {
            throw new RegistroException("El código de una figura debe tener el formato FG-0001 (FG- y cuatro dígitos).");
        }
    }

    // --- GETTERS Y SETTERS CON VALIDACIÓN  ---

    public int getAlturaCm() {
        return alturaCm;
    }

    public void setAlturaCm(int alturaCm) throws RegistroException {
        if (alturaCm < 5 || alturaCm > 60) {
            throw new RegistroException("La altura debe estar entre 5 y 60 cm.");
        }
        this.alturaCm = alturaCm;
    }

    public boolean isEdicionLimitada() {
        return edicionLimitada;
    }

    // Setter con Boolean (valida obligatoriedad)
    public void setEdicionLimitada(Boolean edicionLimitada) throws RegistroException {
        if (edicionLimitada == null) {
            throw new RegistroException("Debe indicar si es edición limitada (opciones permitidas: sí o no).");
        }
        this.edicionLimitada = edicionLimitada;
    }

    // Setter con String (valida estrictamente "sí"/"si" o "no" desde texto o combo)
    public void setEdicionLimitada(String valor) throws RegistroException {
        if (valor == null || valor.trim().isEmpty()) {
            throw new RegistroException("El campo edición limitada es obligatorio. Opciones permitidas: sí o no.");
        }
        String limpio = valor.trim().toLowerCase();
        if (limpio.equals("sí") || limpio.equals("si")) {
            this.edicionLimitada = true;
        } else if (limpio.equals("no")) {
            this.edicionLimitada = false;
        } else {
            throw new RegistroException("Valor no válido para edición limitada. Solo se permite: sí o no.");
        }
    }

    // --- MÉTODOS DE PRODUCTO Y ETIQUETABLE ---

    @Override
    public String getTipo() {
        return "Figura";
    }

    @Override
    public double calcularPrecioFinal() {
        double subtotal = getPrecioBase() + (300.0 * alturaCm);
        if (edicionLimitada) {
            return subtotal * 1.20; // Recargo del 20% sobre el subtotal
        }
        return subtotal;
    }

    @Override
    public String generarEtiqueta() {
        String textoLimitada = edicionLimitada ? "sí" : "no";
        return alturaCm + " cm, edición limitada: " + textoLimitada;
    }
}
