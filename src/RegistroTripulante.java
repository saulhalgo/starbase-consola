import java.io.Serializable;

// Clase serializable para guardar y recuperar un registro simple en disco
public class RegistroTripulante implements Serializable {
    private static final long serialVersionUID = 1L; // Versión de compatibilidad de la clase

    private String nombre;
    private String rol;

    public RegistroTripulante(String nombre, String rol) {
        this.nombre = nombre;
        this.rol = rol;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }
}