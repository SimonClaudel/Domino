package ar.edu.unlu.domino.vista;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.modelo.Ficha;
import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import java.util.List;

public interface IVista {

    void setControlador(ControladorDomino controlador);

    void iniciar();

    String solicitarNombreJugador();

    void mostrarMensaje(String mensaje);

    void mostrarError(String error);

    void mostrarMarcador(

            String turnoActual,

            int puntosJugador,
            int cantidadFichasRival,
            int cantidadFichasPozo

            );

    void mostrarMano(List<Ficha> manoJugador);

    void mostrarMesa(EstadoMesaDTO estadoMesa);

    void mostrarFinRonda(ResultadoRondaDTO resultadoRonda);

    void mostrarFinPartida(ResultadoPartidaDTO resultadoPartida);

}
