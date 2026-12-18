package cl.duoc.maquinaria.model;

public enum EstadoReparacion {
    RECIBIDO("Recibido"),
    EN_REPARACION("En reparación"),
    FINALIZADO("Finalizado");

    private final String descripcion;

    EstadoReparacion(String descripcion) {
        this.descripcion = descripcion;
    }

    @Override
    public String toString() {
        return descripcion;
    }

    public static EstadoReparacion desdeDescripcion(String descripcion) {
        for (EstadoReparacion estado : values()) {
            if (estado.descripcion.equals(descripcion)) {
                return estado;
            }
        }
        throw new IllegalArgumentException("Estado de reparación no válido.");
    }
}
