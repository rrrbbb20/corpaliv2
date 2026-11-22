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
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "solicitud_colaboracion")
public class SolicitudColaboracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_seguimiento", nullable = false, unique = true, length = 36)
    private String codigoSeguimiento;

    @Column(name = "nombre_contacto", nullable = false, length = 120)
    private String nombreContacto;

    @Column(length = 150)
    private String organizacion;

    @Column(length = 150)
    private String email;

    @Column(length = 30)
    private String telefono;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_colaboracion_id", nullable = false)
    private TipoColaboracion tipoColaboracion;

    @Column(name = "programa_id")
    private Long programaId;

    @Column(name = "producto_id")
    private Long productoId;

    @Column(length = 2000)
    private String mensaje;

    @Column(name = "acepta_privacidad", nullable = false)
    private boolean aceptaPrivacidad;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estado = EstadoSolicitud.RECIBIDA;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    protected SolicitudColaboracion() {
    }

    public SolicitudColaboracion(String nombreContacto, String organizacion, String email,
                                 String telefono, TipoColaboracion tipoColaboracion,
                                 Long programaId, Long productoId, String mensaje,
                                 boolean aceptaPrivacidad) {
        this.codigoSeguimiento = UUID.randomUUID().toString();
        this.nombreContacto = nombreContacto;
        this.organizacion = organizacion;
        this.email = email;
        this.telefono = telefono;
        this.tipoColaboracion = tipoColaboracion;
        this.programaId = programaId;
        this.productoId = productoId;
        this.mensaje = mensaje;
        this.aceptaPrivacidad = aceptaPrivacidad;
        this.estado = EstadoSolicitud.RECIBIDA;
    }

    @PrePersist
    void alCrear() {
        if (codigoSeguimiento == null) {
            codigoSeguimiento = UUID.randomUUID().toString();
        }
        fechaCreacion = Instant.now();
        fechaActualizacion = fechaCreacion;
    }

    @PreUpdate
    void alActualizar() {
        fechaActualizacion = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public String getNombreContacto() {
        return nombreContacto;
    }

    public void setNombreContacto(String nombreContacto) {
        this.nombreContacto = nombreContacto;
    }

    public String getOrganizacion() {
        return organizacion;
    }

    public void setOrganizacion(String organizacion) {
        this.organizacion = organizacion;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public TipoColaboracion getTipoColaboracion() {
        return tipoColaboracion;
    }

    public Long getProgramaId() {
        return programaId;
    }

    public Long getProductoId() {
        return productoId;
    }

    public String getMensaje() {
        return mensaje;
    }

    public boolean isAceptaPrivacidad() {
        return aceptaPrivacidad;
    }

    public EstadoSolicitud getEstado() {
        return estado;
    }

    public void setEstado(EstadoSolicitud estado) {
        this.estado = estado;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public Instant getFechaActualizacion() {
        return fechaActualizacion;
    }
}
