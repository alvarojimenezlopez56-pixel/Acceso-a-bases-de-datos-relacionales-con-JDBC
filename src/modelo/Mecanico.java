package modelo;

/**
 * Representa una fila de la tabla {@code mecanicos} (Criterio g).
 * POJO sencillo con atributos privados, constructores, getters, setters y {@code toString()}.
 */
public class Mecanico {

    private int id;
    private String nombre;
    private String especialidad;
    private String telefono; // puede ser null
    private int reparacionesCompletadas;

    public Mecanico() {
    }

    public Mecanico(int id, String nombre, String especialidad, String telefono, int reparacionesCompletadas) {
        this.id = id;
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.telefono = telefono;
        this.reparacionesCompletadas = reparacionesCompletadas;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public int getReparacionesCompletadas() {
        return reparacionesCompletadas;
    }

    public void setReparacionesCompletadas(int reparacionesCompletadas) {
        this.reparacionesCompletadas = reparacionesCompletadas;
    }

    @Override
    public String toString() {
        return "Mecanico [id=" + id + ", nombre=" + nombre + ", especialidad=" + especialidad
                + ", telefono=" + (telefono != null ? telefono : "N/D")
                + ", reparacionesCompletadas=" + reparacionesCompletadas + "]";
    }
}
