package cl.utopia.model;

public class TallerGrupal extends Inscripcion {

    private String disciplina;
    private int duracionClaseMin;

    public TallerGrupal() {
        this.idTipo = 3;
    }

    public TallerGrupal(String codigo, Socio socio, String fechaInicio, int duracionMeses,
                        String horario, String estado, String disciplina, int duracionClaseMin) {
        super(codigo, 3, socio, fechaInicio, duracionMeses, horario, estado);
        this.disciplina = disciplina;
        this.duracionClaseMin = duracionClaseMin;
    }

    public String getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(String disciplina) {
        this.disciplina = disciplina;
    }

    public int getDuracionClaseMin() {
        return duracionClaseMin;
    }

    public void setDuracionClaseMin(int duracionClaseMin) {
        this.duracionClaseMin = duracionClaseMin;
    }

    @Override
    public String getTipoNombre() {
        return "Taller grupal";
    }

    @Override
    public String obtenerDetalle() {
        return disciplina + " (" + duracionClaseMin + " min)";
    }

    @Override
    public int calcularValorTotal() {
        int tarifaMensual = 20000 + (duracionClaseMin > 45 ? 5000 : 0);
        return tarifaMensual * duracionMeses;
    }
}