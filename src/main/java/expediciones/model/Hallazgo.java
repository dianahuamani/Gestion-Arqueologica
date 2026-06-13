package expediciones.model;

import java.time.LocalDate;

public class Hallazgo {

    private String    codigo;
    private String    nombre;
    private String    tipo;
    private LocalDate fechaDescubrimiento;
    private String    codigoExpedicion;

    public Hallazgo() {}

    public Hallazgo(String codigo, String nombre, String tipo,
                    LocalDate fechaDescubrimiento, String codigoExpedicion) {
        this.codigo               = codigo;
        this.nombre               = nombre;
        this.tipo                 = tipo;
        this.fechaDescubrimiento  = fechaDescubrimiento;
        this.codigoExpedicion     = codigoExpedicion;
    }

    public String    getCodigo()                          { return codigo; }
    public void      setCodigo(String codigo)             { this.codigo = codigo; }

    public String    getNombre()                          { return nombre; }
    public void      setNombre(String nombre)             { this.nombre = nombre; }

    public String    getTipo()                            { return tipo; }
    public void      setTipo(String tipo)                 { this.tipo = tipo; }

    public LocalDate getFechaDescubrimiento()             { return fechaDescubrimiento; }
    public void      setFechaDescubrimiento(LocalDate f)  { this.fechaDescubrimiento = f; }

    public String    getCodigoExpedicion()                { return codigoExpedicion; }
    public void      setCodigoExpedicion(String e)        { this.codigoExpedicion = e; }

    @Override
    public String toString() { return codigo + " - " + nombre; }
}
