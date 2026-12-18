// Nuevo en lección de Composición: clase Hangar que contiene y coordina una NaveEspacial
public class Hangar {
    private int numero;
    private char sector;
    private NaveEspacial naveAsignada;

    Hangar(int numero, char sector, NaveEspacial naveAsignada) {
        this.numero = numero;
        this.sector = Character.toUpperCase(sector);
        this.naveAsignada = naveAsignada;
        if (this.naveAsignada != null) {
            this.naveAsignada.setSectorAsignado(this.sector);
        }
    }

    public int getNumero() {
        return numero;
    }

    public char getSector() {
        return sector;
    }

    public NaveEspacial getNaveAsignada() {
        return naveAsignada;
    }

    public void mostrarResumenHangar() {
        System.out.println("Hangar 0" + numero + " (Sector " + sector + "):");
        if (naveAsignada != null) {
            System.out.println("  Nave asignada: " + naveAsignada.getNombre() + " | Combustible: " + naveAsignada.getCombustible() + "%");
        } else {
            System.out.println("  Sin nave asignada.");
        }
    }
}