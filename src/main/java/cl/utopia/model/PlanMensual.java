package cl.utopia.model;

public class PlanMensual extends Inscripcion {

    private int diasSemana;
    private boolean accesoPiscina;

    public PlanMensual() {
        this.idTipo = 1;
    }

    public PlanMensual(String codigo, Socio socio, String fechaInicio, int duracionMeses,
                       String horario, String estado, int diasSemana, boolean accesoPiscina) {
        super(codigo, 1, socio, fechaInicio, duracionMeses, horario, estado);
        this.diasSemana = diasSemana;
        this.accesoPiscina = accesoPiscina;
    }

    public int getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(int diasSemana) {
        this.diasSemana = diasSemana;
    }

    public boolean isAccesoPiscina() {
        return accesoPiscina;
    }

    public void setAccesoPiscina(boolean accesoPiscina) {
        this.accesoPiscina = accesoPiscina;
    }

    @Override
    public String getTipoNombre() {
        return "Plan mensual";
    }

    @Override
    public String obtenerDetalle() {
        return diasSemana + " días/sem" + (accesoPiscina ? " | Con piscina" : " | Sin piscina");
    }

    @Override
    public int calcularValorTotal() {
        int tarifaMensual = 25000 + (accesoPiscina ? 8000 : 0);
        return tarifaMensual * duracionMeses;
    }
}