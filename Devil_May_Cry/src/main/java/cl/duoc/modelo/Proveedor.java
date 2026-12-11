package cl.duoc.modelo;

import cl.duoc.excepcion.RegistroException;

import java.util.List;

public class Proveedor {

    private static final List<String> PAISES_PERMITIDOS = List.of(
            "Japón", "Estados Unidos", "España", "Chile"
    );

    private String codigo;
    private String nombreEmpresa;
    private String paisOrigen;
    private String numeroTelefono;

    public Proveedor(String codigo, String nombreEmpresa, String paisOrigen, String numeroTelefono) throws RegistroException {
        setCodigo(codigo);
        setNombreEmpresa(nombreEmpresa);
        setPaisOrigen(paisOrigen);
        setNumeroTelefono(numeroTelefono);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) throws RegistroException {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new RegistroException("El código del proveedor es obligatorio.");
        }
        String normalizado = codigo.trim().toUpperCase();
        if (!normalizado.matches("^PRV-\\d{3}$")) {
            throw new RegistroException("El código del proveedor debe tener el formato PRV-001 (PRV- y tres dígitos).");
        }
        this.codigo = normalizado;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) throws RegistroException {
        if (nombreEmpresa == null || nombreEmpresa.trim().isEmpty()) {
            throw new RegistroException("El nombre de la empresa es obligatorio y no puede estar vacío.");
        }
        this.nombreEmpresa = nombreEmpresa.trim();
    }

    public String getPaisOrigen() {
        return paisOrigen;
    }

    public void setPaisOrigen(String paisOrigen) throws RegistroException {
        if (paisOrigen == null || paisOrigen.trim().isEmpty()) {
            throw new RegistroException("El país de origen es obligatorio. Opciones permitidas: Japón, Estados Unidos, España o Chile.");
        }
        String limpio = paisOrigen.trim();
        String paisValido = PAISES_PERMITIDOS.stream()
                .filter(p -> p.equalsIgnoreCase(limpio))
                .findFirst()
                .orElseThrow(() -> new RegistroException(
                        "País no válido. Solo se permite: Japón, Estados Unidos, España o Chile."
                ));
        this.paisOrigen = paisValido;
    }

    public String getNumeroTelefono() {
        return numeroTelefono;
    }

    public void setNumeroTelefono(String numeroTelefono) throws RegistroException {
        if (numeroTelefono == null || numeroTelefono.trim().isEmpty()) {
            throw new RegistroException("El teléfono es obligatorio.");
        }
        String limpio = numeroTelefono.trim();
        if (!limpio.matches("^\\d{9}$")) {
            throw new RegistroException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.numeroTelefono = limpio;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombreEmpresa;
    }
}
