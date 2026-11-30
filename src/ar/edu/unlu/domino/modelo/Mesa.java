package ar.edu.unlu.domino.modelo;

import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Mesa implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Ficha> fichasColocadas;

    public Mesa() {
        this.fichasColocadas = new ArrayList<>();
    }

    public boolean estaVacia() {
        return fichasColocadas.isEmpty();
    }

    public Integer getExtremoIzquierdo() {

        if (estaVacia()) {
            return null;
        }
        return fichasColocadas.get(0).getLadoIzquierdo();
    }

    public Integer getExtremoDerecho() {

        if (estaVacia()) {
            return null;
        }
        return fichasColocadas.get(fichasColocadas.size() - 1).getLadoDerecho();
    }

    public boolean puedeColocarse(Ficha ficha, Extremo extremo) {

        if (ficha == null) {
            return false;
        }
        if (estaVacia()) {
            return true;
        }
        if (extremo == null) {
            return false;
        }
        if (extremo == Extremo.IZQUIERDA) {
            return ficha.contieneValor(getExtremoIzquierdo());
        }
        if (extremo == Extremo.DERECHA) {
            return ficha.contieneValor(getExtremoDerecho());
        }
        return false;
    }

    public void colocarFicha(Ficha ficha, Extremo extremo) throws JugadaInvalidaException {

        if(!puedeColocarse(ficha, extremo)) {
            throw new JugadaInvalidaException("La ficha no se pudo colocar en el extremo indicado");
        }

        if(estaVacia()) {
            fichasColocadas.add(ficha);
            return;
        }

        if (extremo == Extremo.IZQUIERDA) {

            int extIzqActual = getExtremoIzquierdo();
            Ficha orientada;

            if (ficha.getLadoDerecho() == extIzqActual) {
                orientada = ficha;
            } else {
                orientada = ficha.invertida();
            }

            fichasColocadas.add(0, orientada);
        }
        else if (extremo == Extremo.DERECHA) {

            int extDerActual = getExtremoDerecho();
            Ficha orientada;

            if (ficha.getLadoIzquierdo() == extDerActual) {
                orientada = ficha;
            } else {
                orientada = ficha.invertida();
            }

            fichasColocadas.add(orientada);
        }
    }

    public EstadoMesaDTO obtenerEstadoDTO() {
        return new EstadoMesaDTO(fichasColocadas, getExtremoIzquierdo(), getExtremoDerecho());
    }
}
