// Nuevo en lección de Relaciones: entidad Tripulante relacionada con una NaveEspacial
public class Tripulante {
    private String nombre;
    private String rol;
    private NaveEspacial naveAsignada;

    Tripulante(String nombre, String rol, NaveEspacial naveAsignada) {
        this.nombre = nombre;
        this.rol = rol;
        this.naveAsignada = naveAsignada;
    }

    public String getNombre() {
        return nombre;
    }

    public String getRol() {
        return rol;
    }

    public NaveEspacial getNaveAsignada() {
        return naveAsignada;
    }

    public void asignarNave(NaveEspacial nuevaNave) {
        this.naveAsignada = nuevaNave;
    }

    public void mostrarAsignacion() {
        String infoNave = (naveAsignada != null)
                ? naveAsignada.getNombre() + " (Sector " + naveAsignada.getSectorAsignado() + ")"
                : "Sin nave asignada";
        System.out.println("Tripulante: " + nombre + " [" + rol + "] -> " + infoNave);
    }
}