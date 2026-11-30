package ar.edu.unlu.domino.modelo.dto;

import java.io.Serializable;

public class JugadorRankingDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final int victorias;

    public JugadorRankingDTO(String nombre, int victorias) {

        this.nombre = nombre;
        this.victorias = victorias;
    }

    public String getNombre(){
        return nombre;
    }

    public int getVictorias(){
        return victorias;
    }
}
