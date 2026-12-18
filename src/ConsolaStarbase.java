import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class ConsolaStarbase {
    public static void main(String[] args) {
        String nombreConsola = "STARBASE CONSOLE";
        int numeroHangar = 1;
        char sectorHangar = 'A';
        double porcentajeCombustible = 82.5;
        boolean entornoListo = true;

        double consumoPrueba = 12.5;
        porcentajeCombustible -= consumoPrueba;

        double combustibleMinimo = 50.0;
        boolean combustibleSuficiente = porcentajeCombustible >= combustibleMinimo;
        boolean sistemaListoOperar = entornoListo && combustibleSuficiente;

        System.out.println(nombreConsola + " - Iniciando sistema...");
        System.out.println("Hangar 0" + numeroHangar + " (Sector " + sectorHangar + "): revision completada.");
        System.out.println("Combustible restante tras prueba (-" + consumoPrueba + "%): " + porcentajeCombustible + "%");

        String nivelCombustible = clasificarCombustible(porcentajeCombustible, combustibleMinimo);
        System.out.println("Nivel de combustible: " + nivelCombustible);

        if (sistemaListoOperar) {
            System.out.println("Estado Hangar 0" + numeroHangar + ": OPERATIVO");
        } else {
            System.out.println("Estado Hangar 0" + numeroHangar + ": BLOQUEADO");
        }

        String[] sectoresHangar = {"A1", "A2", "A3"};
        mostrarSectores(numeroHangar, sectoresHangar);
        ejecutarDiagnostico(numeroHangar, sectoresHangar.length);

        String[][] tableroBahias = {
                {"B01", "B02", "B03"},
                {"B04", "B05", "B06"}
        };
        mostrarTableroBahias(numeroHangar, tableroBahias);

        String codigoPrincipal = "  b01 ";
        String resumenCodigo = resumirCodigoBahia(codigoPrincipal);
        System.out.println("Revision de codigo principal: " + resumenCodigo);

        System.out.println("Bahia consultada (fila 2, col 3): " + obtenerBahiaSegura(tableroBahias, 1, 2));
        System.out.println("Consulta fuera de rango: " + obtenerBahiaSegura(tableroBahias, 5, 0));

        double objetivoCombustible = 75.0;
        while (porcentajeCombustible < objetivoCombustible) {
            porcentajeCombustible += 10.0;
            if (porcentajeCombustible > 100.0) {
                porcentajeCombustible = 100.0;
            }
            System.out.println("Recargando combustible... actual: " + porcentajeCombustible + "%");
        }
        System.out.println("Combustible al cierre de revision: " + porcentajeCombustible + "%");

        NaveEspacial naveActiva = new NaveExploracion("Exploradora Alfa", 82.5, 180);
        naveActiva.consumirCombustible(consumoPrueba);
        naveActiva.setSectorAsignado(sectorHangar);
        System.out.println("Nave registrada: " + naveActiva.getNombre() + " (combustible actual: " + naveActiva.getCombustible() + "%)");
        naveActiva.mostrarEstado();
        naveActiva.ejecutarProtocoloMision();

        MonitorTelemetria monitorTelemetria = new MonitorTelemetria();
        monitorTelemetria.imprimirTelemetria(naveActiva);

        Hangar hangarPrincipal = new Hangar(numeroHangar, sectorHangar, naveActiva);
        hangarPrincipal.mostrarResumenHangar();

        Tripulante oficialVuelo = new Tripulante("Elena Vance", "Oficial de Navegacion", naveActiva);
        oficialVuelo.mostrarAsignacion();

        NaveEspacial navePolimorfica = new NaveExploracion("Sonda Orion", 90.0, 250);
        navePolimorfica.setSectorAsignado(sectorHangar);
        navePolimorfica.consumirCombustible(5.0);
        navePolimorfica.mostrarEstado();

        Collection<NaveEspacial> flotasHangar = new ArrayList<>();
        flotasHangar.add(naveActiva);
        flotasHangar.add(navePolimorfica);

        System.out.println("Naves en coleccion del hangar: " + flotasHangar.size());
        for (NaveEspacial nave : flotasHangar) {
            System.out.println(" - En flota: " + nave.getNombre() + " (" + nave.getCombustible() + "%)");
        }

        List<NaveEspacial> colaDespegue = new ArrayList<>();
        colaDespegue.add(naveActiva);
        colaDespegue.add(navePolimorfica);

        System.out.println("Total en cola de despegue: " + colaDespegue.size());
        System.out.println("Primera nave en turno: " + colaDespegue.get(0).getNombre());

        NaveEspacial primeraNaveGenerica = obtenerPrimeroSiExiste(colaDespegue);
        if (primeraNaveGenerica != null) {
            System.out.println("Primer elemento generico (nave): " + primeraNaveGenerica.getNombre());
        }

        Predicate<NaveEspacial> tieneCombustibleOptimo = nave -> nave.getCombustible() >= 70.0;
        System.out.println("Exploradora Alfa combustible optimo?: " + tieneCombustibleOptimo.test(naveActiva));

        Consumer<NaveEspacial> imprimirResumenNave = nave ->
                System.out.println(" - Lambda cola: " + nave.getNombre() + " [" + nave.getCombustible() + "%]");
        colaDespegue.forEach(imprimirResumenNave);

        List<String> navesListas = colaDespegue.stream()
                .filter(tieneCombustibleOptimo)
                .map(NaveEspacial::getNombre)
                .toList();
        System.out.println("Naves listas via Stream: " + navesListas);

        Set<String> sectoresVerificados = new HashSet<>();
        sectoresVerificados.add("A1");
        sectoresVerificados.add("A2");
        sectoresVerificados.add("A1");

        System.out.println("Sectores unicos verificados: " + sectoresVerificados.size());
        System.out.println("Contiene sector A2?: " + sectoresVerificados.contains("A2"));

        Map<String, NaveEspacial> navesPorBahia = new HashMap<>();
        navesPorBahia.put("B01", naveActiva);
        navesPorBahia.put("B02", navePolimorfica);

        NaveEspacial naveEnB01 = navesPorBahia.get("B01");
        System.out.println("Nave en bahia B01: " + (naveEnB01 != null ? naveEnB01.getNombre() : "Vacia"));

        String nombreEnB99 = buscarNaveEnBahia(navesPorBahia, "B99")
                .map(NaveEspacial::getNombre)
                .orElse("Sin nave asignada");
        System.out.println("Consulta Optional bahia B99: " + nombreEnB99);

        LocalDate fechaInspeccion = LocalDate.now();
        LocalDate proximaRevision = fechaInspeccion.plusDays(7);
        System.out.println("Fecha inspeccion: " + fechaInspeccion + " | Proxima revision: " + proximaRevision);

        Queue<String> colaRevisiones = new ArrayDeque<>();
        colaRevisiones.offer("Chequeo escudos");
        colaRevisiones.offer("Calibracion sensores");

        System.out.println("Siguiente revision en cola: " + colaRevisiones.peek());
        String revisionAtendida = colaRevisiones.poll();
        System.out.println("Atendiendo: " + revisionAtendida + " | Pendientes: " + colaRevisiones.size());

        String resumenBitacora = guardarBitacoraHangar(numeroHangar, nivelCombustible, porcentajeCombustible);
        System.out.println("Bitacora: " + resumenBitacora);

        String detalleEvento = "Inspeccion " + fechaInspeccion + " (proxima: " + proximaRevision + ")";
        System.out.println("Evento archivo: " + registrarEventoBitacora(numeroHangar, detalleEvento));

        System.out.println("Serializacion: " + probarSerializacionTripulante());
        System.out.println("Concurrencia: " + ejecutarChequeoConcurrente(naveActiva.getNombre()));

        // --- Etapa 06: Algoritmos ---

        // 1. Busquedas (lineal y binaria)
        int[] codigosSectorOrdenados = {101, 104, 108, 115, 120};
        System.out.println("Busqueda lineal codigo 108 -> indice: " + busquedaLineal(codigosSectorOrdenados, 108));
        System.out.println("Busqueda binaria codigo 115 -> indice: " + busquedaBinaria(codigosSectorOrdenados, 115));

        // 2. Ordenamientos (Selection Sort)
        int[] codigosSectorDesordenados = {115, 101, 120, 104, 108};
        ordenarPorSeleccion(codigosSectorDesordenados);
        System.out.println("Codigos de sector ordenados (Selection Sort): " + Arrays.toString(codigosSectorDesordenados));
        System.out.println("Busqueda binaria tras ordenar (codigo 115) -> indice: " + busquedaBinaria(codigosSectorDesordenados, 115));

        // 3. Recursividad
        System.out.println("Suma recursiva de unidades (1 a 4): " + sumarUnidadesRecursivo(4));

        // 4. BFS y 5. DFS sobre GrafoSector
        GrafoSector mapaSectores = new GrafoSector();
        mapaSectores.agregarConexion("S1", "S2");
        mapaSectores.agregarConexion("S1", "S3");
        mapaSectores.agregarConexion("S2", "S4");
        mapaSectores.agregarConexion("S3", "S4");
        System.out.println("Recorrido BFS desde S1: " + recorrerBfs(mapaSectores, "S1"));
        System.out.println("Recorrido DFS desde S1: " + recorrerDfs(mapaSectores, "S1"));

        // 6. Dijkstra (pesos >= 0)
        Map<String, List<RutaSector>> redConPesos = new HashMap<>();
        redConPesos.put("S1", List.of(new RutaSector("S2", 4), new RutaSector("S3", 2)));
        redConPesos.put("S2", List.of(new RutaSector("S4", 5)));
        redConPesos.put("S3", List.of(new RutaSector("S2", 1), new RutaSector("S4", 8)));
        redConPesos.put("S4", List.of());
        System.out.println("Distancias minimas desde S1 (Dijkstra): " + calcularDijkstra(redConPesos, "S1"));

        // 7. Bellman-Ford (pesos negativos y deteccion de ciclos negativos)
        Map<String, List<RutaSector>> redConNegativos = new HashMap<>();
        redConNegativos.put("S1", List.of(new RutaSector("S2", 5), new RutaSector("S3", 2)));
        redConNegativos.put("S2", List.of(new RutaSector("S4", 2)));
        redConNegativos.put("S3", List.of(new RutaSector("S2", -4)));
        redConNegativos.put("S4", List.of());
        System.out.println("Distancias minimas desde S1 (Bellman-Ford): " + calcularBellmanFord(redConNegativos, "S1"));

        // 8. Floyd-Warshall (todos-a-todos)
        int inf = 1_000_000_000;
        int[][] matrizInicial = {
                {0,   4,   inf},
                {inf, 0,   2},
                {3,   inf, 0}
        };
        int[][] caminosMinimos = calcularFloydWarshall(matrizInicial, inf);
        System.out.println("Matriz Floyd-Warshall (S1 -> S3): " + caminosMinimos[0][2]);
        System.out.println("Matriz Floyd-Warshall (S2 -> S1): " + caminosMinimos[1][0]);

        // 9. Backtracking
        String[] nombresSuministros = {"Celda", "Bateria", "Sensor"};
        int[] pesosSuministros = {2, 3, 4};
        System.out.println("Combinaciones de suministros (<= 5): " + buscarCombinacionesCapacidad(nombresSuministros, pesosSuministros, 5));

        // 10. Greedy
        List<VentanaOperacion> ventanasDisponibles = new ArrayList<>(List.of(
                new VentanaOperacion("Escudos", 1, 4),
                new VentanaOperacion("Sensores", 3, 5),
                new VentanaOperacion("Propulsores", 0, 6),
                new VentanaOperacion("Comunicaciones", 5, 8)
        ));
        System.out.println("Ventanas seleccionadas (Greedy): " + seleccionarVentanasGreedy(ventanasDisponibles));

        // 11. Programacion dinamica (bottom-up)
        int[] costoAvance = {0, 2, 3, 2, 5};
        int[] costoSalto =  {0, 0, 4, 6, 3};
        System.out.println("Costo minimo acumulado hasta sector 4 (DP): " + calcularCostoMinimoDinamico(4, costoAvance, costoSalto));

        // 12. Two Pointers
        int[] cargasOrdenadas = {10, 20, 30, 45, 60};
        System.out.println("Two Pointers (par que suma 75 en cargas ordenadas): " + existeParConSuma(cargasOrdenadas, 75));

        // 13. Sliding Window
        int[] consumosPorCiclo = {12, 8, 15, 5, 20};
        System.out.println("Sliding Window (maxima suma de 3 ciclos): " + maxSumaVentanaFija(consumosPorCiclo, 3));

        // 14. Prefix Sum
        int[] sumaPrefijos = construirSumaPrefijos(consumosPorCiclo);
        System.out.println("Prefix Sum (suma de indices 1 a 3): " + consultarSumaRango(sumaPrefijos, 1, 3));

        // 15. Union-Find
        UnionFindSector redSectores = new UnionFindSector(4);
        redSectores.unir(0, 1);
        redSectores.unir(1, 2);
        System.out.println("Union-Find (0 y 2 conectados?): " + redSectores.mismoGrupo(0, 2));
        System.out.println("Union-Find (0 y 3 conectados?): " + redSectores.mismoGrupo(0, 3));

        // 16. Kruskal y 17. Prim (MST)
        List<TramoConexion> tramosCandidatos = List.of(
                new TramoConexion(0, 1, 4),
                new TramoConexion(0, 2, 1),
                new TramoConexion(1, 2, 2),
                new TramoConexion(1, 3, 5),
                new TramoConexion(2, 3, 3)
        );
        System.out.println("Costo minimo MST (Kruskal): " + calcularKruskal(4, tramosCandidatos));
        System.out.println("Costo minimo MST (Prim desde 0): " + calcularPrim(4, tramosCandidatos, 0));

        // Nuevo en Etapa 07 (Terminal): muestra el directorio actual donde se ejecuta el proceso
        System.out.println("Directorio de trabajo (user.dir): " + System.getProperty("user.dir"));
    }

    // --- Estructuras auxiliares de Etapa 06 ---

    private static class RutaSector {
        final String destino;
        final int costo;

        RutaSector(String destino, int costo) {
            this.destino = destino;
            this.costo = costo;
        }
    }

    private static class VentanaOperacion {
        final String tarea;
        final int inicio;
        final int fin;

        VentanaOperacion(String tarea, int inicio, int fin) {
            this.tarea = tarea;
            this.inicio = inicio;
            this.fin = fin;
        }
    }

    private static class UnionFindSector {
        private final int[] padre;
        private final int[] tamano;

        UnionFindSector(int cantidadElementos) {
            this.padre = new int[cantidadElementos];
            this.tamano = new int[cantidadElementos];
            for (int i = 0; i < cantidadElementos; i++) {
                this.padre[i] = i;
                this.tamano[i] = 1;
            }
        }

        int buscarRaiz(int x) {
            if (padre[x] != x) {
                padre[x] = buscarRaiz(padre[x]);
            }
            return padre[x];
        }

        boolean unir(int a, int b) {
            int raizA = buscarRaiz(a);
            int raizB = buscarRaiz(b);
            if (raizA == raizB) {
                return false;
            }
            if (tamano[raizA] < tamano[raizB]) {
                padre[raizA] = raizB;
                tamano[raizB] += tamano[raizA];
            } else {
                padre[raizB] = raizA;
                tamano[raizA] += tamano[raizB];
            }
            return true;
        }

        boolean mismoGrupo(int a, int b) {
            return buscarRaiz(a) == buscarRaiz(b);
        }
    }

    private static class TramoConexion {
        final int origen;
        final int destino;
        final int costo;

        TramoConexion(int origen, int destino, int costo) {
            this.origen = origen;
            this.destino = destino;
            this.costo = costo;
        }
    }

    // --- Metodos de Etapa 06 ---

    public static int busquedaLineal(int[] datos, int objetivo) {
        if (datos == null) {
            return -1;
        }
        for (int i = 0; i < datos.length; i++) {
            if (datos[i] == objetivo) {
                return i;
            }
        }
        return -1;
    }

    public static int busquedaBinaria(int[] datosOrdenados, int objetivo) {
        if (datosOrdenados == null) {
            return -1;
        }
        int izquierda = 0;
        int derecha = datosOrdenados.length - 1;
        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            if (datosOrdenados[medio] == objetivo) {
                return medio;
            } else if (datosOrdenados[medio] < objetivo) {
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }
        return -1;
    }

    public static void ordenarPorSeleccion(int[] datos) {
        if (datos == null || datos.length <= 1) {
            return;
        }
        for (int i = 0; i < datos.length - 1; i++) {
            int indiceMinimo = i;
            for (int j = i + 1; j < datos.length; j++) {
                if (datos[j] < datos[indiceMinimo]) {
                    indiceMinimo = j;
                }
            }
            if (indiceMinimo != i) {
                int temporal = datos[i];
                datos[i] = datos[indiceMinimo];
                datos[indiceMinimo] = temporal;
            }
        }
    }

    public static int sumarUnidadesRecursivo(int n) {
        if (n <= 0) {
            return 0;
        }
        return n + sumarUnidadesRecursivo(n - 1);
    }

    public static List<String> recorrerBfs(GrafoSector grafo, String inicio) {
        List<String> ordenVisita = new ArrayList<>();
        if (grafo == null || inicio == null) {
            return ordenVisita;
        }
        Set<String> visitados = new HashSet<>();
        Queue<String> cola = new ArrayDeque<>();
        visitados.add(inicio);
        cola.offer(inicio);

        while (!cola.isEmpty()) {
            String actual = cola.poll();
            ordenVisita.add(actual);
            for (String vecino : grafo.obtenerVecinos(actual)) {
                if (!visitados.contains(vecino)) {
                    visitados.add(vecino);
                    cola.offer(vecino);
                }
            }
        }
        return ordenVisita;
    }

    public static List<String> recorrerDfs(GrafoSector grafo, String inicio) {
        List<String> ordenVisita = new ArrayList<>();
        if (grafo == null || inicio == null) {
            return ordenVisita;
        }
        Set<String> visitados = new HashSet<>();
        dfsRecursivo(grafo, inicio, visitados, ordenVisita);
        return ordenVisita;
    }

    private static void dfsRecursivo(GrafoSector grafo, String actual, Set<String> visitados, List<String> ordenVisita) {
        if (actual == null || visitados.contains(actual)) {
            return;
        }
        visitados.add(actual);
        ordenVisita.add(actual);
        for (String vecino : grafo.obtenerVecinos(actual)) {
            if (!visitados.contains(vecino)) {
                dfsRecursivo(grafo, vecino, visitados, ordenVisita);
            }
        }
    }

    public static Map<String, Integer> calcularDijkstra(Map<String, List<RutaSector>> grafo, String inicio) {
        Map<String, Integer> distancia = new HashMap<>();
        if (grafo == null || inicio == null || !grafo.containsKey(inicio)) {
            return distancia;
        }
        for (String nodo : grafo.keySet()) {
            distancia.put(nodo, Integer.MAX_VALUE);
        }
        distancia.put(inicio, 0);

        PriorityQueue<RutaSector> colaPrioridad = new PriorityQueue<>(Comparator.comparingInt(r -> r.costo));
        colaPrioridad.offer(new RutaSector(inicio, 0));

        while (!colaPrioridad.isEmpty()) {
            RutaSector actual = colaPrioridad.poll();
            int distActual = distancia.getOrDefault(actual.destino, Integer.MAX_VALUE);
            if (actual.costo > distActual) {
                continue;
            }
            for (RutaSector arista : grafo.getOrDefault(actual.destino, List.of())) {
                if (arista.costo < 0) {
                    continue;
                }
                int nuevaDistancia = distActual + arista.costo;
                if (nuevaDistancia < distancia.getOrDefault(arista.destino, Integer.MAX_VALUE)) {
                    distancia.put(arista.destino, nuevaDistancia);
                    colaPrioridad.offer(new RutaSector(arista.destino, nuevaDistancia));
                }
            }
        }
        return distancia;
    }

    public static Map<String, Integer> calcularBellmanFord(Map<String, List<RutaSector>> grafo, String inicio) {
        if (grafo == null || inicio == null || !grafo.containsKey(inicio)) {
            return Map.of();
        }
        Set<String> vertices = new LinkedHashSet<>(grafo.keySet());
        for (List<RutaSector> aristas : grafo.values()) {
            if (aristas != null) {
                for (RutaSector arista : aristas) {
                    vertices.add(arista.destino);
                }
            }
        }

        Map<String, Integer> distancia = new HashMap<>();
        for (String v : vertices) {
            distancia.put(v, Integer.MAX_VALUE);
        }
        distancia.put(inicio, 0);

        int totalVertices = vertices.size();
        for (int i = 1; i < totalVertices; i++) {
            boolean huboCambio = false;
            for (String origen : vertices) {
                int distOrigen = distancia.get(origen);
                if (distOrigen == Integer.MAX_VALUE) {
                    continue;
                }
                for (RutaSector arista : grafo.getOrDefault(origen, List.of())) {
                    int nuevaDist = distOrigen + arista.costo;
                    if (nuevaDist < distancia.get(arista.destino)) {
                        distancia.put(arista.destino, nuevaDist);
                        huboCambio = true;
                    }
                }
            }
            if (!huboCambio) {
                break;
            }
        }

        for (String origen : vertices) {
            int distOrigen = distancia.get(origen);
            if (distOrigen == Integer.MAX_VALUE) {
                continue;
            }
            for (RutaSector arista : grafo.getOrDefault(origen, List.of())) {
                if (distOrigen + arista.costo < distancia.get(arista.destino)) {
                    return null;
                }
            }
        }
        return distancia;
    }

    public static int[][] calcularFloydWarshall(int[][] matrizAdyacencia, int infinito) {
        int n = matrizAdyacencia.length;
        int[][] dist = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                dist[i][j] = matrizAdyacencia[i][j];
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] == infinito) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (dist[k][j] == infinito) {
                        continue;
                    }
                    int viaIntermedio = dist[i][k] + dist[k][j];
                    if (viaIntermedio < dist[i][j]) {
                        dist[i][j] = viaIntermedio;
                    }
                }
            }
        }
        return dist;
    }

    public static List<List<String>> buscarCombinacionesCapacidad(String[] nombres, int[] pesos, int capacidadMaxima) {
        List<List<String>> resultados = new ArrayList<>();
        if (nombres == null || pesos == null || nombres.length != pesos.length || capacidadMaxima < 0) {
            return resultados;
        }
        backtrackSuministros(0, nombres, pesos, capacidadMaxima, 0, new ArrayList<>(), resultados);
        return resultados;
    }

    private static void backtrackSuministros(
            int indice,
            String[] nombres,
            int[] pesos,
            int capacidadMaxima,
            int pesoActual,
            List<String> seleccionActual,
            List<List<String>> resultados) {
        if (pesoActual > capacidadMaxima) {
            return;
        }
        if (indice == nombres.length) {
            if (!seleccionActual.isEmpty()) {
                resultados.add(new ArrayList<>(seleccionActual));
            }
            return;
        }
        if (pesoActual + pesos[indice] <= capacidadMaxima) {
            seleccionActual.add(nombres[indice]);
            backtrackSuministros(indice + 1, nombres, pesos, capacidadMaxima, pesoActual + pesos[indice], seleccionActual, resultados);
            seleccionActual.remove(seleccionActual.size() - 1);
        }
        backtrackSuministros(indice + 1, nombres, pesos, capacidadMaxima, pesoActual, seleccionActual, resultados);
    }

    public static List<String> seleccionarVentanasGreedy(List<VentanaOperacion> ventanas) {
        List<String> seleccionadas = new ArrayList<>();
        if (ventanas == null || ventanas.isEmpty()) {
            return seleccionadas;
        }
        List<VentanaOperacion> ordenadas = new ArrayList<>(ventanas);
        ordenadas.sort(Comparator.comparingInt(v -> v.fin));

        int ultimoFin = Integer.MIN_VALUE;
        for (VentanaOperacion ventana : ordenadas) {
            if (ventana.inicio >= ultimoFin) {
                seleccionadas.add(ventana.tarea);
                ultimoFin = ventana.fin;
            }
        }
        return seleccionadas;
    }

    public static int calcularCostoMinimoDinamico(int destino, int[] costoAvance, int[] costoSalto) {
        if (destino <= 0) {
            return 0;
        }
        int[] dp = new int[destino + 1];
        dp[0] = 0;
        dp[1] = costoAvance[1];

        for (int i = 2; i <= destino; i++) {
            int desdeAnterior = dp[i - 1] + costoAvance[i];
            int desdeDosAtras = dp[i - 2] + costoSalto[i];
            dp[i] = Math.min(desdeAnterior, desdeDosAtras);
        }
        return dp[destino];
    }

    public static boolean existeParConSuma(int[] datosOrdenados, int objetivo) {
        if (datosOrdenados == null || datosOrdenados.length < 2) {
            return false;
        }
        int izquierda = 0;
        int derecha = datosOrdenados.length - 1;
        while (izquierda < derecha) {
            int sumaActual = datosOrdenados[izquierda] + datosOrdenados[derecha];
            if (sumaActual == objetivo) {
                return true;
            } else if (sumaActual < objetivo) {
                izquierda++;
            } else {
                derecha--;
            }
        }
        return false;
    }

    public static int maxSumaVentanaFija(int[] datos, int tamanoVentana) {
        if (datos == null || tamanoVentana <= 0 || datos.length < tamanoVentana) {
            return 0;
        }
        int sumaVentana = 0;
        for (int i = 0; i < tamanoVentana; i++) {
            sumaVentana += datos[i];
        }
        int maximaSuma = sumaVentana;
        for (int fin = tamanoVentana; fin < datos.length; fin++) {
            sumaVentana += datos[fin] - datos[fin - tamanoVentana];
            if (sumaVentana > maximaSuma) {
                maximaSuma = sumaVentana;
            }
        }
        return maximaSuma;
    }

    public static int[] construirSumaPrefijos(int[] datos) {
        if (datos == null) {
            return new int[1];
        }
        int[] prefijo = new int[datos.length + 1];
        for (int i = 0; i < datos.length; i++) {
            prefijo[i + 1] = prefijo[i] + datos[i];
        }
        return prefijo;
    }

    public static int consultarSumaRango(int[] prefijo, int inicio, int fin) {
        if (prefijo == null || inicio < 0 || fin < inicio || fin >= prefijo.length - 1) {
            return 0;
        }
        return prefijo[fin + 1] - prefijo[inicio];
    }

    public static int calcularKruskal(int cantidadNodos, List<TramoConexion> aristas) {
        if (cantidadNodos <= 1 || aristas == null || aristas.isEmpty()) {
            return 0;
        }
        List<TramoConexion> ordenadas = new ArrayList<>(aristas);
        ordenadas.sort(Comparator.comparingInt(a -> a.costo));

        UnionFindSector uf = new UnionFindSector(cantidadNodos);
        int costoTotal = 0;
        int aristasElegidas = 0;

        for (TramoConexion tramo : ordenadas) {
            if (uf.unir(tramo.origen, tramo.destino)) {
                costoTotal += tramo.costo;
                aristasElegidas++;
                if (aristasElegidas == cantidadNodos - 1) {
                    break;
                }
            }
        }
        return costoTotal;
    }

    public static int calcularPrim(int cantidadNodos, List<TramoConexion> aristas, int inicio) {
        if (cantidadNodos <= 1 || aristas == null || aristas.isEmpty() || inicio < 0 || inicio >= cantidadNodos) {
            return 0;
        }
        List<List<TramoConexion>> adyacencia = new ArrayList<>();
        for (int i = 0; i < cantidadNodos; i++) {
            adyacencia.add(new ArrayList<>());
        }
        for (TramoConexion tramo : aristas) {
            adyacencia.get(tramo.origen).add(new TramoConexion(tramo.origen, tramo.destino, tramo.costo));
            adyacencia.get(tramo.destino).add(new TramoConexion(tramo.destino, tramo.origen, tramo.costo));
        }

        boolean[] enArbol = new boolean[cantidadNodos];
        PriorityQueue<TramoConexion> frontera = new PriorityQueue<>(Comparator.comparingInt(a -> a.costo));
        enArbol[inicio] = true;
        frontera.addAll(adyacencia.get(inicio));

        int costoTotal = 0;
        int nodosConectados = 1;

        while (!frontera.isEmpty() && nodosConectados < cantidadNodos) {
            TramoConexion candidata = frontera.poll();
            if (enArbol[candidata.destino]) {
                continue;
            }
            enArbol[candidata.destino] = true;
            costoTotal += candidata.costo;
            nodosConectados++;

            for (TramoConexion siguiente : adyacencia.get(candidata.destino)) {
                if (!enArbol[siguiente.destino]) {
                    frontera.offer(siguiente);
                }
            }
        }
        return costoTotal;
    }

    // --- Metodos de etapas anteriores ---

    public static String ejecutarChequeoConcurrente(String nombreNave) {
        ExecutorService ejecutor = Executors.newSingleThreadExecutor();
        Runnable tareaSensores = () -> {
            String hiloActual = Thread.currentThread().getName();
            System.out.println(" [Hilo " + hiloActual + "] Sensores verificados en " + nombreNave);
        };
        ejecutor.submit(tareaSensores);
        ejecutor.shutdown();
        try {
            boolean termino = ejecutor.awaitTermination(2, TimeUnit.SECONDS);
            return termino ? "Chequeo completado" : "Tiempo de espera agotado";
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return "Chequeo interrumpido";
        }
    }

    public static String probarSerializacionTripulante() {
        Path archivoSer = Path.of("registro-tripulante.ser");
        RegistroTripulante original = new RegistroTripulante("Elena Vance", "Oficial de Navegacion");
        try {
            try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(archivoSer))) {
                salida.writeObject(original);
            }
            try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivoSer))) {
                RegistroTripulante recuperado = (RegistroTripulante) entrada.readObject();
                return "OK -> " + recuperado.getNombre() + " (" + recuperado.getRol() + ")";
            }
        } catch (IOException | ClassNotFoundException ex) {
            return "Error en serializacion: " + ex.getMessage();
        }
    }

    public static String registrarEventoBitacora(int hangar, String detalle) {
        Path archivo = Path.of("bitacora-hangar-0" + hangar + ".txt");
        List<String> nuevaLinea = List.of("Evento: " + detalle);
        try {
            Files.write(
                    archivo,
                    nuevaLinea,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            boolean existe = Files.exists(archivo);
            List<String> contenido = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            return "Existe=" + existe + ", total lineas=" + contenido.size();
        } catch (IOException ex) {
            return "Error al anexar evento: " + ex.getMessage();
        }
    }

    public static Optional<NaveEspacial> buscarNaveEnBahia(Map<String, NaveEspacial> mapa, String codigoBahia) {
        if (mapa == null || codigoBahia == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(mapa.get(codigoBahia));
    }

    public static <T> T obtenerPrimeroSiExiste(List<T> elementos) {
        if (elementos == null || elementos.isEmpty()) {
            return null;
        }
        return elementos.get(0);
    }

    public static String clasificarCombustible(double combustibleActual, double minimoRequerido) {
        if (combustibleActual >= 70.0) {
            return "OPTIMO";
        } else if (combustibleActual >= minimoRequerido) {
            return "ACEPTABLE";
        } else {
            return "CRITICO";
        }
    }

    public static void mostrarSectores(int hangar, String[] sectores) {
        System.out.println("Sectores asignados al Hangar 0" + hangar + ":");
        for (String sector : sectores) {
            System.out.println(" - Sector " + sector);
        }
    }

    public static void ejecutarDiagnostico(int hangar, int rondas) {
        for (int ronda = 1; ronda <= rondas; ronda++) {
            System.out.println("Diagnostico Hangar 0" + hangar + " - Ronda " + ronda + " de " + rondas + ": OK");
        }
    }

    public static void mostrarTableroBahias(int hangar, String[][] bahias) {
        System.out.println("Tablero de bahias del Hangar 0" + hangar + ":");
        for (int fila = 0; fila < bahias.length; fila++) {
            String lineaFila = "  Fila " + (fila + 1) + ": ";
            for (int columna = 0; columna < bahias[fila].length; columna++) {
                lineaFila += bahias[fila][columna];
                if (columna < bahias[fila].length - 1) {
                    lineaFila += " | ";
                }
            }
            System.out.println(lineaFila);
        }
    }

    public static String resumirCodigoBahia(String codigoCrudo) {
        if (codigoCrudo == null) {
            return "SIN_CODIGO (longitud: 0, formato Bnn: false)";
        }
        String limpio = codigoCrudo.trim().toUpperCase();
        boolean formatoValido = limpio.length() == 3 && limpio.startsWith("B");
        return limpio + " (longitud: " + limpio.length() + ", formato Bnn: " + formatoValido + ")";
    }

    public static String obtenerBahiaSegura(String[][] bahias, int fila, int columna) {
        try {
            return bahias[fila][columna];
        } catch (ArrayIndexOutOfBoundsException ex) {
            return "NO_DISPONIBLE (indice fuera de rango)";
        }
    }

    public static String guardarBitacoraHangar(int hangar, String nivelCombustible, double combustibleFinal) {
        Path archivo = Path.of("bitacora-hangar-01.txt");
        List<String> lineas = List.of(
                "Hangar 0" + hangar,
                "Nivel combustible: " + nivelCombustible,
                "Combustible final: " + combustibleFinal + "%"
        );
        try {
            Files.write(archivo, lineas, StandardCharsets.UTF_8);
            List<String> leidas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            return "Guardado en " + archivo.getFileName() + " (" + leidas.size() + " lineas)";
        } catch (IOException ex) {
            return "Error al guardar bitacora: " + ex.getMessage();
        }
    }
}