package cl.utopia.model;

public abstract class Inscripcion implements Facturable {

    protected String codigo;
    protected int idTipo;
    protected Socio socio;
    protected String fechaInicio;
    protected int duracionMeses;
    protected String horario;
    protected String estado;

    public Inscripcion() {
    }

    public Inscripcion(String codigo, int idTipo, Socio socio, String fechaInicio,
                       int duracionMeses, String horario, String estado) {
        this.codigo = codigo;
        this.idTipo = idTipo;
        this.socio = socio;
        this.fechaInicio = fechaInicio;
        this.duracionMeses = duracionMeses;
        this.horario = horario;
        this.estado = estado;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(int idTipo) {
        this.idTipo = idTipo;
    }

    public Socio getSocio() {
        return socio;
    }

    public void setSocio(Socio socio) {
        this.socio = socio;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public int getDuracionMeses() {
        return duracionMeses;
    }

    public void setDuracionMeses(int duracionMeses) {
        this.duracionMeses = duracionMeses;
    }

    public String getHorario() {
        return horario;
    }

    public void setHorario(String horario) {
        this.horario = horario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}