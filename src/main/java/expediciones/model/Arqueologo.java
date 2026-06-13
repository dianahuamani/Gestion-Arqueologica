package expediciones.model;

public class Arqueologo {

    private String codigo;
    private String nombres;
    private String apellidos;
    private String especialidad;
    private String nacionalidad;
    private int    aniosExperiencia;

    public Arqueologo() {}

    public Arqueologo(String codigo, String nombres, String apellidos,
                      String especialidad, String nacionalidad, int aniosExperiencia) {
        this.codigo           = codigo;
        this.nombres          = nombres;
        this.apellidos        = apellidos;
        this.especialidad     = especialidad;
        this.nacionalidad     = nacionalidad;
        this.aniosExperiencia = aniosExperiencia;
    }

    public String getCodigo()                        { return codigo; }
    public void   setCodigo(String codigo)           { this.codigo = codigo; }

    public String getNombres()                       { return nombres; }
    public void   setNombres(String nombres)         { this.nombres = nombres; }

    public String getApellidos()                     { return apellidos; }
    public void   setApellidos(String apellidos)     { this.apellidos = apellidos; }

    public String getEspecialidad()                  { return especialidad; }
    public void   setEspecialidad(String e)          { this.especialidad = e; }

    public String getNacionalidad()                  { return nacionalidad; }
    public void   setNacionalidad(String n)          { this.nacionalidad = n; }

    public int    getAniosExperiencia()              { return aniosExperiencia; }
    public void   setAniosExperiencia(int a)         { this.aniosExperiencia = a; }

    @Override
    public String toString() { return codigo + " - " + nombres + " " + apellidos; }
}
