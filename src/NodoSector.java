import java.util.ArrayList;
import java.util.List;

// Nodo de arbol jerarquico
public class NodoSector {
    String nombre;
    List<NodoSector> hijos = new ArrayList<>();

    public NodoSector(String nombre) {
        this.nombre = nombre;
    }

    public void agregarHijo(NodoSector hijo) {
        if (hijo != null) {
            hijos.add(hijo);
        }
    }
}