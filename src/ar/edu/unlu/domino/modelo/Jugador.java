package ar.edu.unlu.domino.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Jugador implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombre;
    private final List<Ficha> mano;
    private  int puntosAcumulados;

    public Jugador(String nombre) {

        if(nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío");
        }

        this.nombre = nombre.trim();
        this.mano = new ArrayList<>();
        this.puntosAcumulados = 0;
    }

    public boolean hayJugadaPosible(Mesa mesa) {

        if(mesa == null) {
            return false;
        }

        for(Ficha ficha: mano) {

            if (ficha != null) {

                if(mesa.puedeColocarse(ficha, Extremo.DERECHA)) {
                    return true;
                }
                if(mesa.puedeColocarse(ficha, Extremo.IZQUIERDA)) {
                    return true;
                }
            }
        }
        return false;
    }

    public void recibirFicha(Ficha ficha) {

        if(ficha == null) {
            throw new IllegalArgumentException("La ficha no puede ser nula");
        }
        mano.add(ficha);
    }

    public void quitarFicha(Ficha ficha) throws JugadaInvalidaException {

        if(ficha == null) {
            throw new JugadaInvalidaException("La ficha a quitar no puede ser nula");
        }

        boolean quitar = mano.remove(ficha);

        if(!quitar) {
            throw new JugadaInvalidaException("El jugador no posee la ficha indicada en su mano");
        }
    }

    public boolean tieneFicha(Ficha ficha) {

        if(ficha == null){
        return false;
        }
        return mano.contains(ficha);
    }

    public int cantidadFichas() {
        return mano.size();
    }

    public void vaciarMano() {
        mano.clear();
    }

    public List<Ficha> getMano() {
        return new ArrayList<>(mano);
    }

    public int calcularPuntosMano() {

        int total = 0;
        for(Ficha ficha: mano){
            total = total + ficha.getPuntos();
        }
        return total;
    }

    public void sumarPuntos(int puntos) {

        if(puntos < 0) {
            throw new IllegalArgumentException("No se pueden sumar puntos negativos");
        }
        this.puntosAcumulados = this.puntosAcumulados + puntos;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntosAcumulados() {
        return puntosAcumulados;
    }
}
