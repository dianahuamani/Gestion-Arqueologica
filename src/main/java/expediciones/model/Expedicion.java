package expediciones.model;

import java.time.LocalDate;

public class Expedicion {

    private String    codigo;
    private String    nombre;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private String    codigoSitio;

    public Expedicion() {}

    public Expedicion(String codigo, String nombre, LocalDate fechaInicio,
                      LocalDate fechaFin, String codigoSitio) {
        this.codigo      = codigo;
        this.nombre      = nombre;
        this.fechaInicio = fechaInicio;
        this.fechaFin    = fechaFin;
        this.codigoSitio = codigoSitio;
    }

    public String    getCodigo()                       { return codigo; }
    public void      setCodigo(String codigo)          { this.codigo = codigo; }

    public String    getNombre()                       { return nombre; }
    public void      setNombre(String nombre)          { this.nombre = nombre; }

    public LocalDate getFechaInicio()                  { return fechaInicio; }
    public void      setFechaInicio(LocalDate f)       { this.fechaInicio = f; }

    public LocalDate getFechaFin()                     { return fechaFin; }
    public void      setFechaFin(LocalDate f)          { this.fechaFin = f; }

    public String    getCodigoSitio()                  { return codigoSitio; }
    public void      setCodigoSitio(String s)          { this.codigoSitio = s; }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}
