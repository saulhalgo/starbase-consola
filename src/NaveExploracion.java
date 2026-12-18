public class NaveExploracion extends NaveEspacial {
    private int alcanceSensores;

    NaveExploracion(String nombre, double combustibleInicial, int alcanceSensores) {
        super(nombre, combustibleInicial);
        this.alcanceSensores = alcanceSensores > 0 ? alcanceSensores : 100;
    }

    public int getAlcanceSensores() {
        return alcanceSensores;
    }

    // Nuevo en lección de Abstracción: implementación concreta del método abstracto de NaveEspacial
    @Override
    public void ejecutarProtocoloMision() {
        System.out.println("Protocolo de " + getNombre() + ": escaneo de sector en radio de " + alcanceSensores + " UA.");
    }

    @Override
    public void mostrarEstado() {
        super.mostrarEstado();
        System.out.println("Alcance de sensores: " + alcanceSensores + " UA");
    }

    public void mostrarReporteExploracion() {
        mostrarEstado();
    }
}