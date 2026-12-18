package cl.duoc.maquinaria.model;

public class Notebook extends Equipo implements Diagnosticable {

    public static final String TIPO = "Notebook";
    private static final double COSTO_BASE = 25000;
    private static final double RECARGO_BATERIA = 15000;

    private double pulgadasPantalla;
    private String estadoBateria;

    public Notebook(String marca, String modelo, String descripcionFalla, EstadoReparacion estado,
                    double pulgadasPantalla, String estadoBateria) {
        super(marca, modelo, descripcionFalla, estado);
        setPulgadasPantalla(pulgadasPantalla);
        setEstadoBateria(estadoBateria);
    }

    public double getPulgadasPantalla() {
        return pulgadasPantalla;
    }

    public void setPulgadasPantalla(double pulgadasPantalla) {
        if (pulgadasPantalla < 11 || pulgadasPantalla > 18) {
            throw new IllegalArgumentException("El tamaño de pantalla debe estar entre 11 y 18 pulgadas.");
        }
        this.pulgadasPantalla = pulgadasPantalla;
    }

    public String getEstadoBateria() {
        return estadoBateria;
    }

    public void setEstadoBateria(String estadoBateria) {
        if (!"Buena".equals(estadoBateria) && !"Regular".equals(estadoBateria)
                && !"Mala".equals(estadoBateria)) {
            throw new IllegalArgumentException("Selecciona un estado válido para la batería.");
        }
        this.estadoBateria = estadoBateria;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        return COSTO_BASE + ("Mala".equals(estadoBateria) ? RECARGO_BATERIA : 0);
    }

    @Override
    public String generarDiagnostico() {
        return "Notebook " + getMarca() + " " + getModelo() + ": " + getDescripcionFalla()
                + ". Batería " + estadoBateria.toLowerCase() + ".";
    }
}
