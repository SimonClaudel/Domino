package ar.edu.unlu.domino.controlador;

import ar.edu.unlu.domino.modelo.*;
import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;

public class ControladorDomino implements IControladorRemoto {

    private IModelo modelo;
    private final String nombreJugador;

    public ControladorDomino(String nombreJugador) {
        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacio");
        }
        this.nombreJugador = nombreJugador;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        if (modeloRemoto == null) {
            throw new IllegalArgumentException("El modelo remoto no puede ser nulo");
        }
        if (modeloRemoto instanceof IModelo) {
            this.modelo = (IModelo) modeloRemoto;
        } else {
            throw new IllegalArgumentException("El modelo remoto no implementa IModelo");
        }
    }

    @Override
    public void actualizar(IObservableRemoto modeloObservado, Object cambio) throws RemoteException {
        if (cambio instanceof EventoPartida) {
            EventoPartida evento = (EventoPartida) cambio;
            mostrarEstadoActual(evento);
        } else {
            System.out.println("[" + nombreJugador + "] Notificacion recibida: " + cambio);
        }
    }

    public void conectar() {
        if (modelo == null) {
            System.out.println("[" + nombreJugador + "] Aun no hay conexion con el modelo.");
            return;
        }

        try {
            modelo.conectarJugador(nombreJugador);
            System.out.println("[" + nombreJugador + "] Conectado a la partida.");
        } catch (NombreEnUsoException e) {
            System.out.println("[" + nombreJugador + "] Nombre ya en uso: " + e.getMessage());
        } catch (RemoteException e) {
            System.out.println("[" + nombreJugador + "] Error remoto al conectar: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[" + nombreJugador + "] Error al conectar: " + e.getMessage());
        }
    }

    public void jugar(Ficha ficha, Extremo extremo) {
        if (modelo == null) {
            System.out.println("[" + nombreJugador + "] Aun no hay conexion con el modelo.");
            return;
        }

        try {
            modelo.jugarFicha(nombreJugador, ficha, extremo);
        } catch (JugadaInvalidaException e) {
            System.out.println("[" + nombreJugador + "] Jugada invalida: " + e.getMessage());
        } catch (RemoteException e) {
            System.out.println("[" + nombreJugador + "] Error remoto al jugar: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[" + nombreJugador + "] Error: " + e.getMessage());
        }
    }

    public void robar() {
        if (modelo == null) {
            System.out.println("[" + nombreJugador + "] Aun no hay conexion con el modelo.");
            return;
        }

        try {
            modelo.robarFicha(nombreJugador);
        } catch (RoboInvalidoException e) {
            System.out.println("[" + nombreJugador + "] No se puede robar: " + e.getMessage());
        } catch (RemoteException e) {
            System.out.println("[" + nombreJugador + "] Error remoto al robar: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[" + nombreJugador + "] Error: " + e.getMessage());
        }
    }

    public void iniciarSiguienteRonda() {
        if (modelo == null) {
            System.out.println("[" + nombreJugador + "] Aun no hay conexion con el modelo.");
            return;
        }

        try {
            modelo.iniciarSiguienteRonda(nombreJugador);
        } catch (RemoteException e) {
            System.out.println("[" + nombreJugador + "] Error remoto al iniciar ronda: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[" + nombreJugador + "] Error al iniciar ronda: " + e.getMessage());
        }
    }

    public void mostrarEstadoActual(EventoPartida evento) {
        if (modelo == null) {
            System.out.println("[" + nombreJugador + "] Aun no hay conexion con el modelo.");
            return;
        }

        try {
            System.out.println("\n==========================================");
            System.out.println("Jugador: " + nombreJugador + " | Evento: " + evento);
            System.out.println("Turno de: " + modelo.turnoDeQuien());
            System.out.println("Puntos de " + nombreJugador + ": " + modelo.puntosDeJugador(nombreJugador));
            System.out.println("Cantidad de fichas del rival: " + modelo.cantidadFichasRival(nombreJugador));
            System.out.println("Cantidad de fichas en el pozo: " + modelo.cantidadFichasPozo());

            EstadoMesaDTO estadoMesa = modelo.estadoMesa();
            System.out.println("Estado de la mesa: " + estadoMesa);

            List<Ficha> mano = modelo.manoJugador(nombreJugador);
            System.out.println("Tu mano: " + mano);

            if (evento == EventoPartida.RONDA_TERMINADA) {
                ResultadoRondaDTO resultadoRonda = modelo.resultadoRonda();
                System.out.println("Resultado de la ronda: " + resultadoRonda);
            } else if (evento == EventoPartida.PARTIDA_TERMINADA) {
                ResultadoPartidaDTO resultadoPartida = modelo.resultadoPartida();
                System.out.println("Resultado de la partida: " + resultadoPartida);
            }

            System.out.println("==========================================\n");
        } catch (RemoteException e) {
            System.out.println("[" + nombreJugador + "] Error remoto al consultar estado: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("[" + nombreJugador + "] No se pudo mostrar el estado: " + e.getMessage());
        }
    }

}
