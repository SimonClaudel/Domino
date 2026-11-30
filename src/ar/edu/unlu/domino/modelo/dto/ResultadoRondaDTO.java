package ar.edu.unlu.domino.modelo.dto;

import ar.edu.unlu.domino.modelo.MotivoFinRonda;

import java.io.Serializable;
import java.util.Map;

public class ResultadoRondaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String ganador;
    private final int puntosGanados;
    private final MotivoFinRonda motivo;
    private final Map<String, Integer> puntosAcumulados;

    public ResultadoRondaDTO(String ganador, int puntosGanados, MotivoFinRonda motivo, Map<String, Integer> puntosAcumulados) {

        this.ganador = ganador;
        this.puntosGanados = puntosGanados;
        this.motivo = motivo;
        this.puntosAcumulados = Map.copyOf(puntosAcumulados);
    }

    public String getGanador(){
        return ganador;
    }

    public int getPuntosGanados(){
        return puntosGanados;
    }

    public MotivoFinRonda getMotivo() {
        return motivo;
    }

    public Map<String, Integer> getPuntosAcumulados() {
        return puntosAcumulados;
    }

    @Override
    public String toString() {

        return "Ganador de la ronda: " + ganador
                + " | Puntos ganados: " + puntosGanados
                + " | Motivo: " + motivo
                + " | Puntos acumulados: " + puntosAcumulados;
    }
}
