package ar.edu.unlu.domino.modelo;

import ar.edu.unlu.domino.modelo.dto.JugadorRankingDTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Ranking implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<String, Integer> victoriasPorJugador;

    public Ranking() {
        this.victoriasPorJugador = new HashMap<>();
    }

    public void registrarVictoria(String nombreJugador) {

        if (nombreJugador == null || nombreJugador.isBlank()) {
            return;
        }

        String clave = nombreJugador.trim();
        Integer actuales = victoriasPorJugador.get(clave);

        if (actuales == null) {
            victoriasPorJugador.put(clave, 1);
        }
        else {
            victoriasPorJugador.put(clave, actuales + 1);
        }
    }

    public List<JugadorRankingDTO> obtenerTop5() {

        List<Map.Entry<String, Integer>> entradas = new ArrayList<>(victoriasPorJugador.entrySet());

        for (int i = 0; i < entradas.size(); i++) {

            for (int j = i + 1; j < entradas.size(); j++) {

                int v1 = entradas.get(i).getValue();
                int v2 = entradas.get(j).getValue();

                if (v2 > v1) {

                    Map.Entry<String, Integer> aux = entradas.get(i);
                    entradas.set(i, entradas.get(j));
                    entradas.set(j, aux);

                }
            }
        }

        List<JugadorRankingDTO> top5 = new ArrayList<>();

        int limite = entradas.size();

        if (limite > 5) {
            limite = 5;
        }

        for (int i = 0; i < limite; i++) {

            Map.Entry<String, Integer> entrada = entradas.get(i);
            top5.add(new JugadorRankingDTO(entrada.getKey(), entrada.getValue()));

        }

        return top5;
    }

    public void reemplazar(Ranking otroRanking) {

        this.victoriasPorJugador.clear();

        if (otroRanking != null && otroRanking.victoriasPorJugador != null) {

            for (Map.Entry<String, Integer> entry : otroRanking.victoriasPorJugador.entrySet()) {
                this.victoriasPorJugador.put(entry.getKey(), entry.getValue());
            }
        }
    }

}
