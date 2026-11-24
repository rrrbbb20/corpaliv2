package cl.corpaliv.vinculacion.model;

public enum EstadoSolicitud {
    RECIBIDA,
    EN_REVISION,
    CONTACTADO,
    CONCRETADO,
    DESCARTADO,
    CANCELADA;

    public boolean permitePasarA(EstadoSolicitud nuevo) {
        return switch (this) {
            case RECIBIDA -> nuevo == EN_REVISION || nuevo == DESCARTADO;
            case EN_REVISION -> nuevo == CONTACTADO || nuevo == DESCARTADO;
            case CONTACTADO -> nuevo == CONCRETADO || nuevo == DESCARTADO;
            case CONCRETADO, DESCARTADO, CANCELADA -> false;
        };
    }
}
