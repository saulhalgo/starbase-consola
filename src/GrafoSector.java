import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Grafo simple basado en lista de adyacencia
public class GrafoSector {
    private final Map<String, List<String>> adyacencias = new HashMap<>();

    public void agregarConexion(String origen, String destino) {
        adyacencias.computeIfAbsent(origen, k -> new ArrayList<>()).add(destino);
        adyacencias.putIfAbsent(destino, new ArrayList<>());
    }

    public List<String> obtenerVecinos(String origen) {
        return adyacencias.getOrDefault(origen, List.of());
    }
}