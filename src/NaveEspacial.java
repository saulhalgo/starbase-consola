public abstract class NaveEspacial implements ReportableTelemetria {
    private String nombre;
    private double combustible;
    private char sectorAsignado = 'A';

    NaveEspacial(String nombre, double combustibleInicial) {
        this.nombre = nombre;
        if (combustibleInicial < 0.0) {
            this.combustible = 0.0;
        } else if (combustibleInicial > 100.0) {
            this.combustible = 100.0;
        } else {
            this.combustible = combustibleInicial;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public double getCombustible() {
        return combustible;
    }

    public char getSectorAsignado() {
        return sectorAsignado;
    }

    public void setSectorAsignado(char sectorAsignado) {
        char sectorLimpio = Character.toUpperCase(sectorAsignado);
        if (sectorLimpio >= 'A' && sectorLimpio <= 'Z') {
            this.sectorAsignado = sectorLimpio;
        }
    }

    protected void actualizarCombustible(double nuevoCombustible) {
        if (nuevoCombustible < 0.0) {
            this.combustible = 0.0;
        } else if (nuevoCombustible > 100.0) {
            this.combustible = 100.0;
        } else {
            this.combustible = nuevoCombustible;
        }
    }

    void consumirCombustible(double cantidad) {
        if (cantidad > 0) {
            actualizarCombustible(this.combustible - cantidad);
        }
    }

    public abstract void ejecutarProtocoloMision();

    // Nuevo en lección de Interfaces: cumple el contrato de ReportableTelemetria
    @Override
    public String generarReporteTelemetria() {
        return "Telemetria [" + nombre + " | Sector " + sectorAsignado + " | Combustible " + combustible + "%]";
    }

    public void mostrarEstado() {
        System.out.println("Nave: " + nombre + " | Sector: " + sectorAsignado + " | Combustible: " + combustible + "%");
    }
}