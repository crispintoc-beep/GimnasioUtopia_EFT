package cl.utopia.model;

public class ClasePersonalizada extends Inscripcion {

    private int sesionesSemana;
    private String nivel;

    public ClasePersonalizada() {
        this.idTipo = 2;
    }

    public ClasePersonalizada(String codigo, Socio socio, String fechaInicio, int duracionMeses,
                              String horario, String estado, int sesionesSemana, String nivel) {
        super(codigo, 2, socio, fechaInicio, duracionMeses, horario, estado);
        this.sesionesSemana = sesionesSemana;
        this.nivel = nivel;
    }

    public int getSesionesSemana() {
        return sesionesSemana;
    }

    public void setSesionesSemana(int sesionesSemana) {
        this.sesionesSemana = sesionesSemana;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    @Override
    public String getTipoNombre() {
        return "Clase personalizada";
    }

    @Override
    public String obtenerDetalle() {
        return sesionesSemana + " sesiones/sem | Nivel: " + nivel;
    }

    @Override
    public int calcularValorTotal() {
        int tarifaMensual = sesionesSemana * 4 * 12000;
        return tarifaMensual * duracionMeses;
    }
}