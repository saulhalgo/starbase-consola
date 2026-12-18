// Nuevo en lección de SOLID inicial: clase con responsabilidad enfocada en mostrar telemetría (SRP + DIP)
public class MonitorTelemetria {
    public void imprimirTelemetria(ReportableTelemetria fuente) {
        if (fuente == null) {
            System.out.println("Telemetria no disponible: fuente nula.");
            return;
        }
        System.out.println(fuente.generarReporteTelemetria());
    }
}