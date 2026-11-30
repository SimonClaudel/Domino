package ar.edu.unlu.domino.modelo.dto;

import ar.edu.unlu.domino.modelo.Ficha;

import java.io.Serializable;
import java.util.List;

public class EstadoMesaDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Ficha> fichasColocadas; // viene orientada(1° valor mira izq, 2° valor mira der) y ordenada de izquierda a derecha
    private final Integer extremoIzquierdo; // extremo libre izquierdo de la mesa
    private final Integer extremoDerecho; // extremo libre derecho de la mesa

    public EstadoMesaDTO(List<Ficha> fichasColocadas, Integer extremoIzquierdo, Integer extremoDerecho) {

        if(fichasColocadas == null) {
            this.fichasColocadas = List.of();
        } else {
            this.fichasColocadas = List.copyOf(fichasColocadas);
        }

        this.extremoIzquierdo = extremoIzquierdo;
        this.extremoDerecho = extremoDerecho;
    }

    public List<Ficha> getFichasColocadas() {
        return fichasColocadas;
    }

    public Integer getExtremoIzquierdo() {
        return extremoIzquierdo;
    }

    public Integer getExtremoDerecho() {
        return extremoDerecho;
    }

    public boolean estaVacia() {
        return fichasColocadas.isEmpty();
    }

    @Override
    public String toString() {

        return "EstadoMesaDTO { " +
                " extremoIzquierdo = " + extremoIzquierdo +
                ", extremoDerecho = " + extremoDerecho +
                ", fichas = " + fichasColocadas +
                '}';
    }
}
