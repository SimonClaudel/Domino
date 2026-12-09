package ar.edu.unlu.domino.modelo;

import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.JugadorRankingDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import ar.edu.unlu.domino.persistencia.GestorPersistencia;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Partida extends ObservableRemoto implements Serializable, IModelo { //implementa IModelo

    private static final long serialVersionUID = 1L;

    private static final int MAX_JUGADORES = 2;
    private final List<Jugador> jugadores = new ArrayList<>(MAX_JUGADORES);
    private boolean esPrimeraRonda;
    private int indiceMano;
    private int indiceTurno;
    private Mesa mesa;
    private Pozo pozo;
    private EstadoPartida estado;
    private final int puntajeObjetivo; // Ideal que se pueda elegir cierto puntaje
    private String ultimoGanadorRonda;
    private int ultimosPuntosGanados;
    private MotivoFinRonda ultimoMotivoFinRonda;
    private final GestorPersistencia gestorPersistencia = new GestorPersistencia();
    private final Ranking ranking = new Ranking();
    private Integer tipoVistaElegida = null;


    public Partida() {

        this.estado = EstadoPartida.ESPERANDO_JUGADORES;
        this.esPrimeraRonda = true;
        this.indiceMano = 0;
        this.indiceTurno = 0;
        this.puntajeObjetivo = 100;

        Ranking rankingInicial;
        try {
            rankingInicial = gestorPersistencia.cargarRanking();
        } catch (Exception e) {
            rankingInicial = new Ranking();
        }
        this.ranking.reemplazar(rankingInicial);
    }


    private void iniciarRonda() {

        if (estado == EstadoPartida.PARTIDA_TERMINADA) {
            throw new IllegalStateException("La partida ya termino");
        }

        if (jugadores.size() < 2) {
            throw new IllegalStateException("Se necesitan 2 jugadores para iniciar una ronda");
        }

        if (estado != EstadoPartida.ESPERANDO_JUGADORES && estado != EstadoPartida.RONDA_TERMINADA) {
            throw new IllegalStateException("No se puede iniciar una ronda en el estado: " + estado);
        }

        mesa = new Mesa();
        pozo = new Pozo();

        for (Jugador jugador : jugadores) {
            jugador.vaciarMano();
        }

        for (int i = 0; i < 7; i++) {

            for (Jugador jugador : jugadores) {

                Ficha ficha = pozo.robar();
                jugador.recibirFicha(ficha);
            }
        }

        if(esPrimeraRonda) {

            int indiceGanador = 0;
            int mejorPuntos = -1;

            for (int i = 0; i < jugadores.size(); i++) {

                Jugador jugador = jugadores.get(i);

                if (jugador != null) {
                    for (Ficha ficha : jugador.getMano()) {

                        if (ficha != null) {

                            int puntosActuales = ficha.getPuntos();

                            if (puntosActuales > mejorPuntos) {
                                mejorPuntos = puntosActuales;
                                indiceGanador = i;
                            }
                        }
                    }
                }
            }

            indiceMano = indiceGanador;
            esPrimeraRonda = false;

        } else {

            if (indiceMano == 0) {
                indiceMano = 1;

            } else {
                indiceMano = 0;
            }
        }
        indiceTurno = indiceMano;
        estado = EstadoPartida.RONDA_EN_CURSO;
    }

    public synchronized void iniciarSiguienteRonda(String nombreJugador) throws RemoteException {

        Jugador jugador = buscarJugadorPorNombre(nombreJugador);

        if (jugadores.isEmpty() || !jugadores.get(0).equals(jugador)) {
            throw new IllegalStateException("Solo el jugador que entro primero puede iniciar la siguiente ronda");
        }

        iniciarRonda();
        notificarObservadores(EventoPartida.RONDA_INICIADA);
    }

    private void avanzarTurno() {

        if (estado != EstadoPartida.RONDA_EN_CURSO) {
            throw new IllegalStateException("No se puede avanzar el turno en el estado actual: " + estado);
        }

        if (jugadores.isEmpty()) {
            throw new IllegalStateException("No hay jugadores conectados");
        }

        if (indiceTurno == 0) {
            indiceTurno = 1;
        } else {
            indiceTurno = 0;
        }
    }

    public synchronized void robarFicha(String nombreJugador) throws RemoteException ,RoboInvalidoException {

        if(estado != EstadoPartida.RONDA_EN_CURSO) {
            throw new IllegalStateException("No se puede robar en el estado actual: " + estado);
        }

        if (jugadores.isEmpty()) {
            throw new IllegalStateException("No hay jugadores conectados");
        }

        Jugador jugador;

        try {
            jugador = buscarJugadorPorNombre(nombreJugador);
            validarTurnoJugador(jugador);

        } catch (JugadaInvalidaException e) {
            throw new RoboInvalidoException(e.getMessage());
        }

        if(jugador.hayJugadaPosible(mesa)) {
            throw new RoboInvalidoException("El jugador no puede robar porque tiene jugadas posibles");
        }
        if(pozo == null) {
            throw new IllegalStateException("El pozo no puede ser nulo");
        }

        Ficha ficha = pozo.robar();
        jugador.recibirFicha(ficha);
        resolverTurno();
        notificarCambioEstado();

    }

    public synchronized void jugarFicha(String nombreJugador, Ficha ficha, Extremo extremo) throws RemoteException ,JugadaInvalidaException {

        if(estado != EstadoPartida.RONDA_EN_CURSO) {
            throw new IllegalStateException("La ronda no esta en curso");
        }

        if(jugadores.isEmpty()) {
            throw new IllegalStateException("No hay jugadores conectados");
        }

        if(ficha == null) {
            throw new IllegalArgumentException("La ficha no puede ser nula");
        }
        if(mesa == null) {
           throw new IllegalStateException("La mesa no puede ser nula");
        }

        boolean mesaVacia = mesa.estaVacia();

        if (!mesaVacia && extremo == null) {
            throw new IllegalArgumentException("El extremo no puede ser nulo");
        }

        Jugador jugador = buscarJugadorPorNombre(nombreJugador);
        validarTurnoJugador(jugador);

        if (!jugador.getMano().contains(ficha)) {
            throw new JugadaInvalidaException("El jugador no tiene esa ficha en la mano");
        }

        if (mesaVacia) {
            mesa.colocarFicha(ficha, Extremo.IZQUIERDA);
        } else {

            if (!mesa.puedeColocarse(ficha, extremo)) {
                throw new JugadaInvalidaException("La ficha no se puede colocar en el extremo indicado");
            }

            mesa.colocarFicha(ficha, extremo);
        }

        jugador.quitarFicha(ficha);

        if (!jugador.getMano().isEmpty()) {

            avanzarTurno();
            resolverTurno();

        } else {
            finalizarRonda(jugador, MotivoFinRonda.DOMINO);
        }
        notificarCambioEstado();
    }

    private void finalizarRonda(Jugador ganador, MotivoFinRonda motivo) {

        if (ganador == null) {
            throw new IllegalArgumentException("El ganador no puede ser nulo");
        }
        if (motivo == null) {
            throw new IllegalArgumentException("El motivo de fin de ronda no puede ser nulo");
        }
        if (estado != EstadoPartida.RONDA_EN_CURSO) {
            throw new IllegalStateException("La ronda no esta en juego actualmente");
        }

        int puntosRonda = 0;

        for (Jugador jugador : jugadores) {

            if (jugador != ganador) {

                int puntosMano = jugador.calcularPuntosMano();
                ganador.sumarPuntos(puntosMano);
                puntosRonda += puntosMano;
            }
        }

        this.ultimoGanadorRonda = ganador.getNombre();
        this.ultimosPuntosGanados = puntosRonda;
        this.ultimoMotivoFinRonda = motivo;
        this.esPrimeraRonda = false;

        if (ganador.getPuntosAcumulados() >= puntajeObjetivo) {

            estado = EstadoPartida.PARTIDA_TERMINADA;
            ranking.registrarVictoria(ganador.getNombre());

        } else {
            estado = EstadoPartida.RONDA_TERMINADA;
        }

        try {
            gestorPersistencia.guardarRanking(ranking);

        } catch (IOException e) {
            System.err.println("No se pudo guardar el ranking en disco: " + e.getMessage());
        }
    }

    private boolean estaRondaBloqueada() {

        if(mesa == null || pozo == null) {
            return false;
        }
        if (jugadores.isEmpty()) {
            return false;
        }
        if(!pozo.estaVacio()) {
            return false;
        }
        for(Jugador jugador: jugadores) {

            if (jugador != null) {

                if(jugador.hayJugadaPosible(mesa)) {
                    return false;
                }
            }
        }

        return true;
    }

    private void resolverRondaBloqueada() {

        if(estado != EstadoPartida.RONDA_EN_CURSO) {
            throw new IllegalStateException("La ronda no esta en juego actualmente");
        }
        if(jugadores.size() != 2) {
            throw new IllegalStateException("Se necesitan 2 jugadores");
        }

        Jugador jugador_0 = jugadores.get(0);
        Jugador jugador_1 = jugadores.get(1);

        int puntos_J0 = jugador_0.calcularPuntosMano();
        int puntos_J1 = jugador_1.calcularPuntosMano();

        Jugador ganador;

        if(puntos_J0 < puntos_J1) {
            ganador = jugador_0;
        } else if (puntos_J1 < puntos_J0) {
            ganador = jugador_1;
        } else {

            if (indiceMano < 0 || indiceMano >= jugadores.size()){
                throw new IllegalStateException("El indice de mano no es valido");
            }
            ganador = jugadores.get(indiceMano);
        }

        finalizarRonda(ganador, MotivoFinRonda.BLOQUEO);
    }

    private Jugador getGanadorPartida() {

        if(estado != EstadoPartida.PARTIDA_TERMINADA) {
            throw new IllegalStateException("La partida no termino todavia");
        }
        if(jugadores.isEmpty()) {
            throw new IllegalStateException("No hay jugadores en la partida");
        }

        Jugador ganador = null;

        for (Jugador jugador : jugadores) {

            if (jugador.getPuntosAcumulados() >= puntajeObjetivo) {

                if (ganador == null) {
                    ganador = jugador;

                } else {

                    if (jugador.getPuntosAcumulados() > ganador.getPuntosAcumulados()) {
                        ganador = jugador;
                    }
                }
            }
        }

        if (ganador == null) {
            throw new IllegalStateException("No se encontro un ganador con el puntaje objetivo");
        }

        return ganador;
    }

    public EstadoMesaDTO obtenerEstadoMesaDTO() {

        if (mesa == null) {
            return new EstadoMesaDTO(new java.util.ArrayList<>(), null, null);
        }

        return mesa.obtenerEstadoDTO();
    }

    public ResultadoPartidaDTO generarResultadoPartidaDTO() {

        if (estado != EstadoPartida.PARTIDA_TERMINADA) {
            throw new IllegalStateException("La partida aun no ha terminado");
        }

        Jugador ganadorPartida = getGanadorPartida();
        Map<String, Integer> puntajes = new LinkedHashMap<>();

        for (Jugador jugador : jugadores) {

            if (jugador != null) {
                puntajes.put(jugador.getNombre(), jugador.getPuntosAcumulados());
            }
        }

        return new ResultadoPartidaDTO(ganadorPartida.getNombre(), puntajes);
    }

    public ResultadoRondaDTO obtenerResultadoRondaDTO() {

        if (ultimoMotivoFinRonda == null) {
            throw new IllegalStateException("No hay un motivo de fin de ronda registrado");
        }

        Map<String, Integer> mapaPuntajes = new LinkedHashMap<>();

        for (Jugador jugador : jugadores) {

            if (jugador != null && jugador.getNombre() != null) {
                mapaPuntajes.put(jugador.getNombre(), jugador.getPuntosAcumulados());
            }
        }

        return new ResultadoRondaDTO(

                ultimoGanadorRonda,
                ultimosPuntosGanados,
                ultimoMotivoFinRonda,
                mapaPuntajes
        );

    }

    private void resolverTurno() {

        if(estado != EstadoPartida.RONDA_EN_CURSO) {
            return;
        }
        if(estaRondaBloqueada()) {

            resolverRondaBloqueada();
            return;
        }

        Jugador jugadorActual = jugadores.get(indiceTurno);
        boolean tieneJugada = jugadorActual.hayJugadaPosible(mesa);
        boolean pozoVacio = pozo.estaVacio();

        if(!tieneJugada && pozoVacio) {
            avanzarTurno();
        }
    }

    private Jugador buscarJugadorPorNombre(String nombreJugador) {

        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no puede ser nulo o vacio");
        }

        String nombreBuscado = nombreJugador.trim();

        for (Jugador jugador : jugadores) {

            if (jugador != null && jugador.getNombre() != null) {

                if (jugador.getNombre().trim().equalsIgnoreCase(nombreBuscado)) {
                    return jugador;
                }
            }
        }
        return null;
    }

    private void validarTurnoJugador(Jugador jugador) throws JugadaInvalidaException {

        if (jugador == null) {
            throw new JugadaInvalidaException("El jugador no puede ser nulo");
        }

        if (indiceTurno < 0 || indiceTurno >= jugadores.size()) {
            throw new IllegalStateException("El indice de turno no es valido");
        }

        Jugador jugadorActual = jugadores.get(indiceTurno);

        if (!jugadorActual.equals(jugador)) {
            throw new JugadaInvalidaException("No es el turno del jugador: " + jugador.getNombre());
        }
    }

    public synchronized void conectarJugador(String nombreJugador) throws RemoteException, NombreEnUsoException {

        if (jugadores.size() >= MAX_JUGADORES) {
            throw new IllegalStateException("La partida ya tiene la cantidad maxima de jugadores");
        }

        if (nombreJugador == null || nombreJugador.isBlank()) {
            throw new IllegalArgumentException("El nombre del jugador no puede ser nulo o vacio");
        }

        String nombreLimpio = nombreJugador.trim();

        if (buscarJugadorPorNombre(nombreJugador) != null) {
            throw new NombreEnUsoException("Ya existe un jugador con el nombre: " + nombreJugador);
        }

        for (Jugador jugadorExistente : jugadores) {

            if (jugadorExistente != null && jugadorExistente.getNombre() != null && jugadorExistente.getNombre().equalsIgnoreCase(nombreLimpio)) {

                throw new NombreEnUsoException("Ya existe un jugador conectado con el nombre: " + nombreLimpio);
            }
        }

        Jugador nuevoJugador = new Jugador(nombreLimpio);

        jugadores.add(nuevoJugador);
        notificarObservadores(EventoPartida.JUGADOR_CONECTADO);

        if (jugadores.size() == MAX_JUGADORES && estado == EstadoPartida.ESPERANDO_JUGADORES) {

            iniciarRonda();
            notificarObservadores(EventoPartida.RONDA_INICIADA);
        }
    }

    private void notificarCambioEstado() throws RemoteException {

        if (estado == EstadoPartida.PARTIDA_TERMINADA) {
            notificarObservadores(EventoPartida.PARTIDA_TERMINADA);

        } else if (estado == EstadoPartida.RONDA_TERMINADA) {
            notificarObservadores(EventoPartida.RONDA_TERMINADA);

        } else if (estado == EstadoPartida.RONDA_EN_CURSO) {
            notificarObservadores(EventoPartida.TURNO_ACTUALIZADO);


        } else {
            notificarObservadores(EventoPartida.JUGADOR_CONECTADO);
        }
    }

    public synchronized void guardarPartida(String nombreArchivo) throws RemoteException {

        if (estado == null) {
            throw new IllegalStateException("No hay un estado de partida valido para guardar.");
        }

        String turnoActual = null;

        if (!jugadores.isEmpty() && indiceTurno >= 0 && indiceTurno < jugadores.size()) {
            turnoActual = jugadores.get(indiceTurno).getNombre();
        }

        EstadoPartidaGuardada snapshot = new EstadoPartidaGuardada(

                estado,
                jugadores,
                mesa,
                pozo,
                indiceTurno,
                turnoActual
        );

        try {
            gestorPersistencia.guardar(nombreArchivo, snapshot);

        } catch (RuntimeException e) {
            throw e;

        } catch (Exception e) {
            throw new RemoteException("Error al guardar la partida: " + e.getMessage(), e);
        }
    }

    public synchronized void cargarPartida(String nombreArchivo) throws RemoteException {

        EstadoPartidaGuardada snapshot;

        try {
            snapshot = gestorPersistencia.cargar(nombreArchivo);

        } catch (RuntimeException e) {
            throw e;

        } catch (Exception e) {
            throw new RemoteException("Error al cargar la partida: " + e.getMessage(), e);
        }

        if (snapshot == null || snapshot.getEstado() == null) {
            throw new IllegalStateException("El archivo guardado no contiene un estado valido.");
        }

        if (this.jugadores.size() < 2) {
            throw new IllegalStateException("No se puede cargar la partida hasta que esten los 2 jugadores conectados.");
        }

        if (snapshot.getJugadores() == null || snapshot.getJugadores().size() < 2) {
            throw new IllegalStateException("El archivo guardado no contiene al menos 2 jugadores.");
        }

        boolean primerJugadorCoincide = false;
        boolean segundoJugadorCoincide = false;

        for (Jugador jugadorActual : this.jugadores) {

            for (Jugador jugadorGuardado : snapshot.getJugadores()) {

                if (jugadorActual.getNombre() != null && jugadorActual.getNombre().equalsIgnoreCase(jugadorGuardado.getNombre())) {

                    if (!primerJugadorCoincide) {
                        primerJugadorCoincide = true;

                    } else {
                        segundoJugadorCoincide = true;
                    }
                }
            }
        }

        if (!primerJugadorCoincide || !segundoJugadorCoincide) {
            throw new IllegalStateException("Los jugadores conectados no coinciden con los de la partida guardada.");
        }

        this.estado = snapshot.getEstado();

        this.jugadores.clear();
        this.jugadores.addAll(snapshot.getJugadores());


        this.mesa = snapshot.getMesa();
        this.pozo = snapshot.getPozo();

        if (!this.jugadores.isEmpty()) {

            int indice = -1;

            if (snapshot.getNombreTurnoActual() != null) {

                for (int i = 0; i < this.jugadores.size(); i++) {

                    if (snapshot.getNombreTurnoActual().equalsIgnoreCase(this.jugadores.get(i).getNombre())) {

                        indice = i;
                        break;
                    }
                }
            }

            if (indice >= 0) {
                this.indiceTurno = indice;

            } else if (snapshot.getIndiceTurnoActual() >= 0 && snapshot.getIndiceTurnoActual() < this.jugadores.size()) {
                this.indiceTurno = snapshot.getIndiceTurnoActual();

            } else {
                this.indiceTurno = 0;
            }
        } else {
            this.indiceTurno = 0;
        }

        notificarCambioEstado();
    }

    @Override
    public boolean hayJugadaPosible(String nombreJugador) throws RemoteException {

        Jugador jugador = buscarJugadorPorNombre(nombreJugador);

        if (mesa == null) {
            return false;
        } else {
            return jugador.hayJugadaPosible(mesa);
        }
    }

    @Override
    public ResultadoRondaDTO resultadoRonda() throws RemoteException {
        return obtenerResultadoRondaDTO();
    }

    @Override
    public ResultadoPartidaDTO resultadoPartida() throws RemoteException {
        return generarResultadoPartidaDTO();
    }

    @Override
    public List<Ficha> manoJugador(String nombreJugador) throws RemoteException {

        Jugador jugador = buscarJugadorPorNombre(nombreJugador);
        return new ArrayList<>(jugador.getMano());
    }

    @Override
    public EstadoMesaDTO estadoMesa() throws RemoteException {
        return obtenerEstadoMesaDTO();
    }

    @Override
    public String turnoDeQuien() throws RemoteException {

        if (jugadores.isEmpty() || indiceTurno < 0 || indiceTurno >= jugadores.size()) {
            throw new IllegalStateException("No hay un turno activo en este momento");
        }

        Jugador jugadorActual = jugadores.get(indiceTurno);
        return jugadorActual.getNombre();
    }

    @Override
    public int puntosDeJugador(String nombreJugador) throws RemoteException {

        Jugador jugador = buscarJugadorPorNombre(nombreJugador);
        return jugador.getPuntosAcumulados();
    }

    @Override
    public int cantidadFichasRival(String nombreJugador) throws RemoteException {

        Jugador jugadorConsultante = buscarJugadorPorNombre(nombreJugador);

        for (Jugador jugador : jugadores) {

            if (jugador != null && jugador != jugadorConsultante) {
                return jugador.getMano().size();
            }
        }
        throw new IllegalStateException("No se encontro un jugador rival");
    }

    @Override
    public int cantidadFichasPozo() throws RemoteException {

        if (pozo == null) {
            throw new IllegalStateException("El pozo no puede ser nulo");
        }
        return pozo.cantidadFichas();
    }

    @Override
    public boolean hayRondaEnCurso() throws RemoteException {
        return estado == EstadoPartida.RONDA_EN_CURSO;
    }

    @Override
    public synchronized List<JugadorRankingDTO> obtenerTop5() throws RemoteException {
        return ranking.obtenerTop5();
    }

    @Override
    public synchronized Integer obtenerTipoVistaPartida() throws RemoteException {
        return this.tipoVistaElegida;
    }

    @Override
    public synchronized int registrarTipoVistaPartida(int tipoVista) throws RemoteException {

        if (tipoVista != 1 && tipoVista != 2) {
            throw new IllegalArgumentException("Tipo de vista invalido: " + tipoVista);
        }
        if (this.tipoVistaElegida == null) {
            this.tipoVistaElegida = tipoVista;
        }
        return this.tipoVistaElegida;
    }

}

