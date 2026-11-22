package cl.corpaliv.vinculacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;

@Entity
@Table(name = "historial_solicitud")
public class HistorialSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudColaboracion solicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", length = 20)
    private EstadoSolicitud estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoSolicitud estadoNuevo;

    @Column(name = "observacion_interna", length = 500)
    private String observacionInterna;

    @Column(name = "usuario_gestor", length = 150)
    private String usuarioGestor;

    @Column(name = "fecha_cambio", nullable = false)
    private Instant fechaCambio;

    protected HistorialSolicitud() {
    }

    public HistorialSolicitud(SolicitudColaboracion solicitud, EstadoSolicitud estadoAnterior,
                              EstadoSolicitud estadoNuevo, String observacionInterna,
                              String usuarioGestor) {
        this.solicitud = solicitud;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.observacionInterna = observacionInterna;
        this.usuarioGestor = usuarioGestor;
    }

    @PrePersist
    void alCrear() {
        fechaCambio = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public SolicitudColaboracion getSolicitud() {
        return solicitud;
    }

    public EstadoSolicitud getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoSolicitud getEstadoNuevo() {
        return estadoNuevo;
    }

    public String getObservacionInterna() {
        return observacionInterna;
    }

    public String getUsuarioGestor() {
        return usuarioGestor;
    }

    public Instant getFechaCambio() {
        return fechaCambio;
    }
}
