package cl.duoc.modelo;

import cl.duoc.excepcion.RegistroException;

//CLASE PADRE Producto
public abstract class Producto implements Etiquetable {

    private String codigo;
    private String nombre;
    private String editorialOFabricante;
    private double precioBase;

    // EstadoProducto (enum): permite 4 estados fijos (Solicitado, En tránsito, En tienda, Vendido)
    private EstadoProducto estado;

    // 'Proveedor' (objeto): guarda la relación completa para acceder directo a su nombre o país sin re-consultar la BD.
    private Proveedor proveedor;

    // Bandera para bloquear la edición del código una vez que el producto fue registrado
    private boolean registrado = false;

    public Producto(String codigo, String nombre, String editorialOFabricante,
                    double precioBase, Proveedor proveedor) throws RegistroException {
        setCodigo(codigo);
        setNombre(nombre);
        setEditorialOFabricante(editorialOFabricante);
        setPrecioBase(precioBase);
        // Regla de negocio: si no se especifica estado al crear, parte por defecto en SOLICITADO.
        this.estado = (estado != null) ? estado : EstadoProducto.SOLICITADO;
        setProveedor(proveedor);
    }

    // Polimorfismo , La clase manga o figura deberan cada una calcular su propio precio
    public abstract double calcularPrecioFinal();

    // metodo auxiliar para mostrar "Manga" o "Figura".
    public abstract String getTipo();

    // Métodos de control para fijar el código tras registrar
    public boolean isRegistrado() {
        return registrado;
    }

    public void marcarComoRegistrado() {
        this.registrado = true;
    }

    // Getters y Setters

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws RegistroException {
        // Regla C5: no permitir modificar el código una vez registrado el producto.
        if (this.registrado) {
            throw new RegistroException("El código del producto no se puede modificar una vez registrado.");
        }
        // Valida que no sea nulo ni espacios en blanco antes de guardar.
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new RegistroException("El código del producto no puede estar vacío.");
        }
        // Normaliza el código eliminando espacios sobrantes y pasándolo a mayúsculas.
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) throws RegistroException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new RegistroException("El nombre del producto es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    public String getEditorialOFabricante() {
        return editorialOFabricante;
    }

    public void setEditorialOFabricante(String editorialOFabricante) throws RegistroException {
        if (editorialOFabricante == null || editorialOFabricante.trim().isEmpty()) {
            throw new RegistroException("La editorial o fabricante es obligatoria.");
        }
        this.editorialOFabricante = editorialOFabricante.trim();
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) throws RegistroException {
        // Regla de dominio: el precio base debe estar estrictamente entre $1.000 y $300.000.
        if (precioBase < 1000 || precioBase > 300000) {
            throw new RegistroException("El precio base debe estar entre $1.000 y $300.000.");
        }
        this.precioBase = precioBase;
    }

    public EstadoProducto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProducto estado) throws RegistroException {
        if (estado == null) {
            throw new RegistroException("El estado del producto no puede ser nulo.");
        }
        this.estado = estado;
    }

    public Proveedor getProveedor() {
        return proveedor;
    }

    public void setProveedor(Proveedor proveedor) throws RegistroException {
        // Regla de dominio: todo producto debe pertenecer a un proveedor existente.
        if (proveedor == null) {
            throw new RegistroException("Debe asignar un proveedor válido al producto.");
        }
        this.proveedor = proveedor;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " ($" + String.format("%,.0f", calcularPrecioFinal()) + ")";
    }
}
