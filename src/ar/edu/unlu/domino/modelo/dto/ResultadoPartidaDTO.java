package ar.edu.unlu.domino.modelo.dto;

import java.io.Serializable;
import java.util.Map;

public class ResultadoPartidaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String ganador;
    private final Map<String, Integer> puntajesFinales;

    public ResultadoPartidaDTO(String ganador, Map<String, Integer> puntajesFinales) {

        if (ganador == null || ganador.trim().isEmpty()) {
            throw new IllegalArgumentException("El ganador no puede estar vacio");
        }

        if (puntajesFinales == null) {
            this.puntajesFinales = Map.of();

        } else {
            this.puntajesFinales = Map.copyOf(puntajesFinales);
        }

        this.ganador = ganador.trim();
    }

    public String getGanador() {
        return ganador;
    }

    public Map<String, Integer> getPuntajesFinales() {
        return puntajesFinales;
    }

    @Override
    public String toString() {

        return "Ganador de la partida: " + ganador
                + " | Puntajes finales: " + puntajesFinales;
    }
}
