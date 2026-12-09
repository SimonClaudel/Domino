package ar.edu.unlu.domino.modelo;

import ar.edu.unlu.domino.modelo.dto.*;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;

import java.rmi.RemoteException;
import java.util.List;

public interface IModelo extends IObservableRemoto {

    public void conectarJugador(String nombreJugador) throws RemoteException, NombreEnUsoException;

    public void jugarFicha(String nombreJugador, Ficha ficha, Extremo extremo) throws RemoteException, JugadaInvalidaException;

    public void robarFicha(String nombreJugador) throws RemoteException, RoboInvalidoException;

    public boolean hayJugadaPosible(String nombreJugador) throws RemoteException;

    boolean hayRondaEnCurso() throws RemoteException;

    public ResultadoRondaDTO resultadoRonda() throws RemoteException;

    public ResultadoPartidaDTO resultadoPartida() throws RemoteException;

    public void iniciarSiguienteRonda(String nombreJugador) throws RemoteException;

    public void guardarPartida(String nombreArchivo) throws RemoteException;

    public void cargarPartida(String nombreArchivo) throws RemoteException;

    public List<Ficha> manoJugador(String nombreJugador) throws RemoteException;

    public EstadoMesaDTO estadoMesa() throws RemoteException;

    public String turnoDeQuien() throws RemoteException;

    public int puntosDeJugador(String nombreJugador) throws RemoteException;

    public int cantidadFichasRival(String nombreJugador) throws RemoteException;

    public int cantidadFichasPozo()  throws  RemoteException;

    public void agregarObservador(IObservadorRemoto o) throws RemoteException;

    public List<JugadorRankingDTO> obtenerTop5() throws RemoteException;

    Integer obtenerTipoVistaPartida() throws RemoteException;

    int registrarTipoVistaPartida(int tipoVista) throws RemoteException;
}
