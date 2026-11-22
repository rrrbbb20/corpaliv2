package cl.corpaliv.contenidos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "historia_impacto")
public class HistoriaImpacto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(length = 300)
    private String resumen;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    @Column(nullable = false)
    private boolean autorizada;

    @Column(nullable = false)
    private boolean anonimizada;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_publicacion", nullable = false, length = 20)
    private EstadoPublicacion estadoPublicacion = EstadoPublicacion.BORRADOR;

    @Column(name = "fecha_publicacion")
    private Instant fechaPublicacion;

    protected HistoriaImpacto() {
    }

    public HistoriaImpacto(String titulo, String resumen, String contenido, String imagenUrl,
                           boolean autorizada, boolean anonimizada,
                           EstadoPublicacion estadoPublicacion) {
        this.titulo = titulo;
        this.resumen = resumen;
        this.contenido = contenido;
        this.imagenUrl = imagenUrl;
        this.autorizada = autorizada;
        this.anonimizada = anonimizada;
        this.estadoPublicacion = estadoPublicacion;
    }

    @PrePersist
    @PreUpdate
    void alGuardar() {
        if (estadoPublicacion == EstadoPublicacion.PUBLICADO && fechaPublicacion == null) {
            fechaPublicacion = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getResumen() {
        return resumen;
    }

    public void setResumen(String resumen) {
        this.resumen = resumen;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public boolean isAutorizada() {
        return autorizada;
    }

    public void setAutorizada(boolean autorizada) {
        this.autorizada = autorizada;
    }

    public boolean isAnonimizada() {
        return anonimizada;
    }

    public void setAnonimizada(boolean anonimizada) {
        this.anonimizada = anonimizada;
    }

    public EstadoPublicacion getEstadoPublicacion() {
        return estadoPublicacion;
    }

    public void setEstadoPublicacion(EstadoPublicacion estadoPublicacion) {
        this.estadoPublicacion = estadoPublicacion;
    }

    public Instant getFechaPublicacion() {
        return fechaPublicacion;
    }
}
