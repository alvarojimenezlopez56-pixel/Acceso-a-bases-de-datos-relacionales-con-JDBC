package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Representa una fila de la tabla {@code reparaciones} (Criterio g).
 * Combina tipos variados ({@code int}, {@code String}, {@code BigDecimal}, {@code Integer} anulable y {@code LocalDate}).
 */
public class Reparacion {

    private int id;
    private String matricula;
    private String descripcion;
    private String estado; // PENDIENTE | EN_CURSO | FINALIZADA
    private BigDecimal coste;
    private Integer kilometros; // columna opcional que puede ser NULL en la BD
    private LocalDate fechaEntrada;
    private int idMecanico; // clave foránea -> mecanicos.id

    public Reparacion() {
    }

    public Reparacion(int id, String matricula, String descripcion, String estado,
                      BigDecimal coste, Integer kilometros, LocalDate fechaEntrada, int idMecanico) {
        this.id = id;
        this.matricula = matricula;
        this.descripcion = descripcion;
        this.estado = estado;
        this.coste = coste;
        this.kilometros = kilometros;
        this.fechaEntrada = fechaEntrada;
        this.idMecanico = idMecanico;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public BigDecimal getCoste() {
        return coste;
    }

    public void setCoste(BigDecimal coste) {
        this.coste = coste;
    }

    public Integer getKilometros() {
        return kilometros;
    }

    public void setKilometros(Integer kilometros) {
        this.kilometros = kilometros;
    }

    public LocalDate getFechaEntrada() {
        return fechaEntrada;
    }

    public void setFechaEntrada(LocalDate fechaEntrada) {
        this.fechaEntrada = fechaEntrada;
    }

    public int getIdMecanico() {
        return idMecanico;
    }

    public void setIdMecanico(int idMecanico) {
        this.idMecanico = idMecanico;
    }

    @Override
    public String toString() {
        return "Reparacion [id=" + id + ", matricula=" + matricula + ", descripcion=" + descripcion
                + ", estado=" + estado + ", coste=" + coste + " EUR"
                + ", km=" + (kilometros != null ? kilometros : "N/D")
                + ", fecha=" + fechaEntrada + ", idMecanico=" + idMecanico + "]";
    }
}
