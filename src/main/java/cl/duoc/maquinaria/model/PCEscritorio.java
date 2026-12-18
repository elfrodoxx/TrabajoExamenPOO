package cl.duoc.maquinaria.model;

public class PCEscritorio extends Equipo implements Diagnosticable {

    public static final String TIPO = "PC de escritorio";
    private static final double COSTO_BASE = 20000;
    private static final double RECARGO_FUENTE = 10000;

    private int potenciaFuente;
    private String tipoGabinete;

    public PCEscritorio(String marca, String modelo, String descripcionFalla,
                        EstadoReparacion estado, int potenciaFuente, String tipoGabinete) {
        super(marca, modelo, descripcionFalla, estado);
        setPotenciaFuente(potenciaFuente);
        setTipoGabinete(tipoGabinete);
    }

    public int getPotenciaFuente() {
        return potenciaFuente;
    }

    public void setPotenciaFuente(int potenciaFuente) {
        if (potenciaFuente < 200 || potenciaFuente > 1500) {
            throw new IllegalArgumentException("La potencia de la fuente debe estar entre 200 y 1500 W.");
        }
        this.potenciaFuente = potenciaFuente;
    }

    public String getTipoGabinete() {
        return tipoGabinete;
    }

    public void setTipoGabinete(String tipoGabinete) {
        if (tipoGabinete == null || tipoGabinete.isBlank()) {
            throw new IllegalArgumentException("El tipo de gabinete no puede estar vacío.");
        }
        this.tipoGabinete = tipoGabinete.trim();
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCosto() {
        return COSTO_BASE + (potenciaFuente > 750 ? RECARGO_FUENTE : 0);
    }

    @Override
    public String generarDiagnostico() {
        return "PC de escritorio " + getMarca() + " " + getModelo() + ": " + getDescripcionFalla()
                + ". Fuente de " + potenciaFuente + " W.";
    }
}
