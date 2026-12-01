package ar.edu.unlu.domino.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class EstadoPartidaGuardada implements Serializable {

    private static final long serialVersionUID = 1L;

    private final EstadoPartida estado;
    private final List<Jugador> jugadores;
    private final Mesa mesa;
    private final Pozo pozo;
    private final int indiceTurnoActual;
    private final String nombreTurnoActual;

    public EstadoPartidaGuardada(

            EstadoPartida estado,
            List<Jugador> jugadores,
            Mesa mesa,
            Pozo pozo,
            int indiceTurnoActual,
            String nombreTurnoActual

    ) {

        if (jugadores == null) {
            this.jugadores = Collections.emptyList();

        } else {
            this.jugadores = new ArrayList<>(jugadores);
        }

        this.estado = estado;
        this.mesa = mesa;
        this.pozo = pozo;
        this.indiceTurnoActual = indiceTurnoActual;
        this.nombreTurnoActual = nombreTurnoActual;

    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public List<Jugador> getJugadores() {
        return Collections.unmodifiableList(jugadores);
    }

    public Mesa getMesa() {
        return mesa;
    }

    public Pozo getPozo() {
        return pozo;
    }

    public int getIndiceTurnoActual() {
        return indiceTurnoActual;
    }

    public String getNombreTurnoActual() {
        return nombreTurnoActual;
    }
}
