package ar.edu.unlu.domino.controlador;

import ar.edu.unlu.domino.modelo.*;
import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.JugadorRankingDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import ar.edu.unlu.domino.vista.IVista;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.Collections;
import java.util.List;

public class ControladorDomino implements IControladorRemoto {

    private IModelo modelo;
    private IVista vista;
    private String nombreJugador;

    public ControladorDomino(IVista vista) {

        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula");
        }

        this.vista = vista;
        this.vista.setControlador(this);
    }

    public String getNombreJugador() {

        if (nombreJugador == null) {
            return "";
        }

        return nombreJugador;
    }

    public String getTurnoActual() {

        if (modelo == null) {
            return "";
        }

        try {
            if (!modelo.hayRondaEnCurso()) {
                return "";
            }

            String turno = modelo.turnoDeQuien();

            if (turno == null) {
                return "";
            }

            return turno;

        } catch (RemoteException | RuntimeException e) {
            return "";
        }
    }

    public boolean esMiTurno() {

        if (modelo == null || nombreJugador == null || nombreJugador.isBlank()) {
            return false;
        }

        try {
            if (!modelo.hayRondaEnCurso()) {
                return false;
            }

            String turnoActual = modelo.turnoDeQuien();

            if (turnoActual == null) {
                return false;
            }

            return turnoActual.equalsIgnoreCase(nombreJugador);

        } catch (RemoteException | RuntimeException e) {
            return false;
        }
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

        if (cambio instanceof EventoPartida evento) {
            manejarEvento(evento);
        } else if (cambio != null) {
            vista.mostrarMensaje(String.valueOf(cambio));
        }
    }

    public boolean registrarJugador() {

        if (modelo == null) {
            vista.mostrarError("Aun no hay conexion con el servidor.");
            return false;
        }

        while (true) {

            String candidato = vista.solicitarNombreJugador();

            if (candidato == null || candidato.isBlank()) {
                vista.mostrarError("El nombre del jugador no puede estar vacio.");
            } else {

                String nombreLimpio = candidato.trim();
                this.nombreJugador = nombreLimpio;

                try {

                    modelo.conectarJugador(nombreLimpio);
                    vista.mostrarMensaje("Conectado a la partida como " + nombreJugador + ".");
                    return true;

                } catch (NombreEnUsoException e) {

                    this.nombreJugador = null;
                    vista.mostrarError("Ese nombre ya esta en uso. Elegi otro.");

                } catch (IllegalStateException e) {

                    this.nombreJugador = null;
                    vista.mostrarError("No se puede unir a la partida: " + e.getMessage());
                    return false;

                } catch (RemoteException e) {

                    this.nombreJugador = null;
                    vista.mostrarError("Error remoto al conectar: " + e.getMessage());
                    return false;

                } catch (RuntimeException e) {

                    this.nombreJugador = null;
                    vista.mostrarError(e.getMessage());
                    return false;
                }
            }
        }
    }

    public void solicitarEstado() {
        consultarYMostrarEstado(false);
    }

    public void jugarFicha(int lado1, int lado2, Extremo extremo) {

        if (modelo == null) {

            vista.mostrarError("Aun no hay conexion con el modelo.");
            return;
        }
        if (nombreJugador == null || nombreJugador.isBlank()) {

            vista.mostrarError("Primero tenes que conectarte con un nombre.");
            return;
        }

        try {

            Ficha ficha = new Ficha(lado1, lado2);
            modelo.jugarFicha(nombreJugador, ficha, extremo);

        } catch (JugadaInvalidaException e) {
            vista.mostrarError("Jugada invalida: " + e.getMessage());

        } catch (RemoteException e) {
            vista.mostrarError("Error remoto al jugar ficha: " + e.getMessage());

        } catch (RuntimeException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void robarFicha() {

        if (modelo == null) {
            vista.mostrarError("Aun no hay conexion con el modelo.");
            return;
        }
        if (nombreJugador == null || nombreJugador.isBlank()) {
            vista.mostrarError("Primero tenes que conectarte con un nombre.");
            return;
        }

        try {
            modelo.robarFicha(nombreJugador);

        } catch (RoboInvalidoException e) {
            vista.mostrarError("No se puede robar ficha: " + e.getMessage());

        } catch (RemoteException e) {
            vista.mostrarError("Error remoto al robar ficha: " + e.getMessage());

        } catch (RuntimeException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    public void iniciarSiguienteRonda() {

        if (modelo == null) {
            vista.mostrarError("Aun no hay conexion con el modelo.");
            return;
        }
        if (nombreJugador == null || nombreJugador.isBlank()) {
            vista.mostrarError("Primero tenes que conectarte con un nombre.");
            return;
        }

        try {
            modelo.iniciarSiguienteRonda(nombreJugador);

        } catch (RemoteException e) {
            vista.mostrarError("Error remoto al iniciar siguiente ronda: " + e.getMessage());

        } catch (RuntimeException e) {
            vista.mostrarError(e.getMessage());
        }
    }

    private void manejarEvento(EventoPartida evento) {

        if (evento == EventoPartida.JUGADOR_CONECTADO) {
            vista.mostrarMensaje("Evento: un jugador se conecto a la partida.");
            consultarYMostrarEstado(false);

        } else if (evento == EventoPartida.RONDA_INICIADA) {
            vista.mostrarMensaje("Evento: la ronda ha iniciado.");
            consultarYMostrarEstado(false);

        } else if (evento == EventoPartida.TURNO_ACTUALIZADO) {
            consultarYMostrarEstado(false);

        } else if (evento == EventoPartida.RONDA_TERMINADA) {
            consultarYMostrarEstado(true);

            try {

                ResultadoRondaDTO resultadoRonda = modelo.resultadoRonda();
                vista.mostrarFinRonda(resultadoRonda);

            } catch (RemoteException | RuntimeException e) {
                vista.mostrarError("No se pudo obtener el resultado de la ronda: " + e.getMessage());
            }

        } else if (evento == EventoPartida.PARTIDA_TERMINADA) {
            consultarYMostrarEstado(true);

            try {
                ResultadoPartidaDTO resultadoPartida = modelo.resultadoPartida();
                vista.mostrarFinPartida(resultadoPartida);

            } catch (RemoteException | RuntimeException e) {
                vista.mostrarError("No se pudo obtener el resultado de la partida: " + e.getMessage());
            }
        } else {
            consultarYMostrarEstado(false);
        }
    }

    private void consultarYMostrarEstado(boolean forzarConsulta) {

        if (modelo == null) {
            vista.mostrarError("Aun no hay conexion con el modelo.");
            return;
        }

        try {
            if (!forzarConsulta && !modelo.hayRondaEnCurso()) {

                EstadoMesaDTO mesaActual = modelo.estadoMesa();
                boolean yaHuboJugadas = mesaActual != null && mesaActual.getFichasColocadas() != null && !mesaActual.getFichasColocadas().isEmpty();

                if (yaHuboJugadas) {
                    vista.mostrarMensaje("La ronda finalizo. Se puede iniciar la siguiente ronda.");
                } else {
                    if (nombreJugador != null && !nombreJugador.isBlank()) {
                        try {
                            modelo.cantidadFichasRival(nombreJugador);
                            return;
                        } catch (RuntimeException ignored) {
                        }
                    }
                    vista.mostrarMensaje("Esperando a que inicie la ronda...");
                }
                return;
            }

            String turnoActual = "";

            if (modelo.hayRondaEnCurso()) {
                turnoActual = modelo.turnoDeQuien();
            }

            int puntos = 0;
            int fichasRival = 0;
            List<Ficha> mano = Collections.emptyList();

            if (nombreJugador != null && !nombreJugador.isBlank()) {

                puntos = modelo.puntosDeJugador(nombreJugador);
                fichasRival = modelo.cantidadFichasRival(nombreJugador);
                mano = modelo.manoJugador(nombreJugador);
            }

            int fichasPozo = modelo.cantidadFichasPozo();
            EstadoMesaDTO mesa = modelo.estadoMesa();

            vista.mostrarMarcador(turnoActual, puntos, fichasRival, fichasPozo);
            vista.mostrarMesa(mesa);
            vista.mostrarMano(mano);

        } catch (RemoteException e) {
            vista.mostrarError("Error remoto al consultar el estado: " + e.getMessage());

        } catch (RuntimeException e) {
            vista.mostrarError("No se pudo actualizar la vista: " + e.getMessage());
        }
    }

    public void guardarPartida(String nombreArchivo) {

        if (modelo == null) {

            if (vista != null) {
                vista.mostrarError("No hay conexion con el modelo.");
            }

            return;
        }

        try {

            modelo.guardarPartida(nombreArchivo);

            if (vista != null) {
                vista.mostrarMensaje("Partida guardada correctamente.");
            }

        } catch (RemoteException e) {

            if (vista != null) {
                vista.mostrarError("Error de red al guardar la partida: " + e.getMessage());
            }

        } catch (Exception e) {

            if (vista != null) {
                vista.mostrarError("No se pudo guardar la partida: " + e.getMessage());
            }
        }
    }

    public void cargarPartida(String nombreArchivo) {

        if (modelo == null) {

            if (vista != null) {
                vista.mostrarError("No hay conexion con el modelo.");
            }

            return;
        }

        try {

            modelo.cargarPartida(nombreArchivo);

            if (vista != null) {
                vista.mostrarMensaje("Partida cargada correctamente.");
            }

        } catch (RemoteException e) {

            if (vista != null) {
                vista.mostrarError("Error de red al cargar la partida: " + e.getMessage());
            }

        } catch (Exception e) {

            if (vista != null) {
                vista.mostrarError("No se pudo cargar la partida: " + e.getMessage());
            }
        }
    }

    public void mostrarTop5() {

        if (modelo == null) {

            if (vista != null) {
                vista.mostrarError("No hay conexion con el modelo.");
            }

            return;
        }

        try {

            List<JugadorRankingDTO> top5 = modelo.obtenerTop5();

            if (vista != null) {

                if (top5 == null || top5.isEmpty()) {
                    vista.mostrarMensaje("\n--- TOP 5 VICTORIAS ---\nTodavia no hay victorias registradas.");

                } else {

                    StringBuilder sb = new StringBuilder("\n--- TOP 5 VICTORIAS ---\n");

                    for (int i = 0; i < top5.size(); i++) {

                        JugadorRankingDTO item = top5.get(i);
                        sb.append((i + 1))

                                .append(". ")
                                .append(item.getNombre())
                                .append(" - ")
                                .append(item.getVictorias())
                                .append(" victorias\n");
                    }

                    vista.mostrarMensaje(sb.toString());
                }
            }
        } catch (RemoteException e) {

            if (vista != null) {
                vista.mostrarError("Error de red al obtener el Top 5: " + e.getMessage());
            }

        } catch (Exception e) {

            if (vista != null) {
                vista.mostrarError("No se pudo obtener el Top 5: " + e.getMessage());
            }
        }
    }

    public void setVista(IVista vista) {

        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula");
        }

        this.vista = vista;
        this.vista.setControlador(this);
    }

    public Integer obtenerTipoVistaPartida() throws RemoteException {

        if (modelo == null) {
            return null;
        }

        return modelo.obtenerTipoVistaPartida();
    }

    public int registrarTipoVistaPartida(int tipoVista) throws RemoteException {

        if (modelo == null) {
            throw new IllegalStateException("Aun no hay conexion con el modelo.");
        }

        return modelo.registrarTipoVistaPartida(tipoVista);
    }

}
