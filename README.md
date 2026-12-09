# Dominó

Dominó en red para **2 jugadores**, hecho en Java con los patrones **MVC** y **Observer** sobre la librería **RMI-MVC** de la cátedra (`LibreriaRMIMVC.jar`).


- Hay **dos interfaces jugables** sobre el mismo modelo.
- La partida se juega a **100 puntos**.

## Diagrama de clases

### Modelo del juego

```mermaid
classDiagram
    direction LR

    class IModelo {
        <<interface>>
        +conectarJugador(String nombre) void
        +jugarFicha(String nombre, Ficha ficha, Extremo extremo) void
        +robarFicha(String nombre) void
        +iniciarSiguienteRonda(String nombre) void
        +guardarPartida(String nombreArchivo) void
        +cargarPartida(String nombreArchivo) void
        +hayJugadaPosible(String nombre) boolean
        +hayRondaEnCurso() boolean
        +manoJugador(String nombre) List~Ficha~
        +estadoMesa() EstadoMesaDTO
        +turnoDeQuien() String
        +puntosDeJugador(String nombre) int
        +cantidadFichasRival(String nombre) int
        +cantidadFichasPozo() int
        +resultadoRonda() ResultadoRondaDTO
        +resultadoPartida() ResultadoPartidaDTO
        +obtenerTop5() List~JugadorRankingDTO~
    }

    class Partida {
        -int MAX_JUGADORES = 2$
        -int puntajeObjetivo = 100
        -List~Jugador~ jugadores
        -boolean esPrimeraRonda
        -int indiceMano
        -int indiceTurno
        -EstadoPartida estado
        -String ultimoGanadorRonda
        -int ultimosPuntosGanados
        -MotivoFinRonda ultimoMotivoFinRonda
        -iniciarRonda() void
        -avanzarTurno() void
        -resolverTurno() void
        -estaRondaBloqueada() boolean
        -resolverRondaBloqueada() void
        -finalizarRonda(Jugador ganador, MotivoFinRonda motivo) void
        -getGanadorPartida() Jugador
        -buscarJugadorPorNombre(String nombre) Jugador
        -validarTurnoJugador(Jugador jugador) void
        -notificarCambioEstado() void
    }

    class Jugador {
        -String nombre
        -List~Ficha~ mano
        -int puntosAcumulados
        +hayJugadaPosible(Mesa mesa) boolean
        +recibirFicha(Ficha ficha) void
        +quitarFicha(Ficha ficha) void
        +tieneFicha(Ficha ficha) boolean
        +cantidadFichas() int
        +getMano() List~Ficha~
        +calcularPuntosMano() int
        +sumarPuntos(int puntos) void
        +vaciarMano() void
    }

    class Mesa {
        -List~Ficha~ fichasColocadas
        +estaVacia() boolean
        +getExtremoIzquierdo() Integer
        +getExtremoDerecho() Integer
        +puedeColocarse(Ficha ficha, Extremo extremo) boolean
        +colocarFicha(Ficha ficha, Extremo extremo) void
        +obtenerEstadoDTO() EstadoMesaDTO
    }

    class Pozo {
        -List~Ficha~ fichas
        -inicializarFichas() void
        -mezclar() void
        +robar() Ficha
        +estaVacio() boolean
        +cantidadFichas() int
    }

    class Ficha {
        -int ladoIzquierdo
        -int ladoDerecho
        +getPuntos() int
        +esDoble() boolean
        +contieneValor(int valor) boolean
        +invertida() Ficha
    }

    class Ranking {
        -Map~String,Integer~ victoriasPorJugador
        +registrarVictoria(String nombre) void
        +obtenerTop5() List~JugadorRankingDTO~
        +reemplazar(Ranking otro) void
    }

    class GestorPersistencia {
        -String carpetaBase
        +guardar(String nombreArchivo, EstadoPartidaGuardada estado) void
        +cargar(String nombreArchivo) EstadoPartidaGuardada
        +guardarRanking(Ranking ranking) void
        +cargarRanking() Ranking
        -resolverArchivo(String nombreArchivo) File
        -resolverArchivoRanking() File
    }

    class EstadoPartidaGuardada {
        -EstadoPartida estado
        -List~Jugador~ jugadores
        -Mesa mesa
        -Pozo pozo
        -int indiceTurnoActual
        -String nombreTurnoActual
    }

    class EstadoPartida {
        <<enumeration>>
        ESPERANDO_JUGADORES
        RONDA_EN_CURSO
        RONDA_TERMINADA
        PARTIDA_TERMINADA
    }

    class MotivoFinRonda {
        <<enumeration>>
        DOMINO
        BLOQUEO
    }

    class Extremo {
        <<enumeration>>
        IZQUIERDA
        DERECHA
    }

    IModelo <|.. Partida
    Partida "1" *-- "2" Jugador
    Partida "1" *-- "1" Mesa
    Partida "1" *-- "1" Pozo
    Partida "1" *-- "1" Ranking
    Partida "1" *-- "1" GestorPersistencia
    Pozo "1" *-- "0..28" Ficha
    Mesa "1" o-- "0..28" Ficha
    Jugador "1" o-- "0..*" Ficha : mano
    Partida --> EstadoPartida
    Partida --> MotivoFinRonda
    Mesa ..> Extremo
    Partida ..> EstadoPartidaGuardada : arma al guardar
    GestorPersistencia ..> EstadoPartidaGuardada : serializa
    GestorPersistencia ..> Ranking : serializa
    EstadoPartidaGuardada o-- Jugador
    EstadoPartidaGuardada o-- Mesa
    EstadoPartidaGuardada o-- Pozo
```

### Arquitectura MVC + RMI, DTOs y excepciones

```mermaid
classDiagram
    direction TB

    class IObservableRemoto {
        <<interface>>
        +agregarObservador(IObservadorRemoto o) void
        +removerObservador(IObservadorRemoto o) void
        +notificarObservadores(Object cambio) void
    }
    class ObservableRemoto {
        <<abstract>>
    }
    class IObservadorRemoto {
        <<interface>>
        +actualizar(IObservableRemoto modelo, Object cambio) void
    }
    class IControladorRemoto {
        <<interface>>
        +setModeloRemoto(T modelo) void
    }

    class IModelo {
        <<interface>>
    }
    class Partida

    class ControladorDomino {
        -IModelo modelo
        -IVista vista
        -String nombreJugador
        +setModeloRemoto(T modeloRemoto) void
        +actualizar(IObservableRemoto modelo, Object cambio) void
        +registrarJugador() boolean
        +solicitarEstado() void
        +jugarFicha(int lado1, int lado2, Extremo extremo) void
        +robarFicha() void
        +iniciarSiguienteRonda() void
        +guardarPartida(String nombreArchivo) void
        +cargarPartida(String nombreArchivo) void
        +mostrarTop5() void
        +getNombreJugador() String
        +getTurnoActual() String
        +esMiTurno() boolean
        -manejarEvento(EventoPartida evento) void
        -consultarYMostrarEstado(boolean forzarConsulta) void
    }

    class IVista {
        <<interface>>
        +setControlador(ControladorDomino controlador) void
        +iniciar() void
        +solicitarNombreJugador() String
        +mostrarMensaje(String mensaje) void
        +mostrarError(String error) void
        +mostrarMarcador(String turnoActual, int puntosJugador, int cantidadFichasRival, int cantidadFichasPozo) void
        +mostrarMano(List~Ficha~ manoJugador) void
        +mostrarMesa(EstadoMesaDTO estadoMesa) void
        +mostrarFinRonda(ResultadoRondaDTO resultadoRonda) void
        +mostrarFinPartida(ResultadoPartidaDTO resultadoPartida) void
    }
    class VistaConsola {
        -ControladorDomino controlador
        -Scanner scanner
    }
    class VistaGrafica {
        -ControladorDomino controlador
        -JFrame ventana
        -EstadoMesaDTO ultimaMesa
        -List~Ficha~ ultimaMano
        -alSeleccionarFicha(Ficha ficha) void
        -ejecutarEnUI(Runnable tarea) void
        -redibujarMesa() void
        -redibujarMano() void
        -redibujarPozo() void
        -redibujarDorsoRival() void
    }

    class EventoPartida {
        <<enumeration>>
        JUGADOR_CONECTADO
        RONDA_INICIADA
        TURNO_ACTUALIZADO
        RONDA_TERMINADA
        PARTIDA_TERMINADA
    }

    class EstadoMesaDTO {
        -List~Ficha~ fichasColocadas
        -Integer extremoIzquierdo
        -Integer extremoDerecho
    }
    class ResultadoRondaDTO {
        -String ganador
        -int puntosGanados
        -MotivoFinRonda motivo
        -Map~String,Integer~ puntosAcumulados
    }
    class ResultadoPartidaDTO {
        -String ganador
        -Map~String,Integer~ puntajesFinales
    }
    class JugadorRankingDTO {
        -String nombre
        -int victorias
    }

    class RuntimeException
    class JugadaInvalidaException
    class RoboInvalidoException
    class NombreEnUsoException

    class MainServidor {
        +main(String[] args)$ void
    }
    class MainCliente {
        +main(String[] args)$ void
        -resolverVista()$ IVista
        -resolverPuertoCliente(String[] args)$ int
        -parsearPuerto(String texto)$ int
    }

    IObservableRemoto <|.. ObservableRemoto
    IObservableRemoto <|-- IModelo
    ObservableRemoto <|-- Partida
    IModelo <|.. Partida
    IObservadorRemoto <|-- IControladorRemoto
    IControladorRemoto <|.. ControladorDomino
    IVista <|.. VistaConsola
    IVista <|.. VistaGrafica

    ControladorDomino --> IModelo : consulta y ordena (RMI)
    ControladorDomino --> IVista : muestra
    VistaConsola --> ControladorDomino : acciones del usuario
    VistaGrafica --> ControladorDomino : acciones del usuario
    Partida ..> IObservadorRemoto : notifica EventoPartida
    Partida ..> EventoPartida : emite
    Partida ..> EstadoMesaDTO : devuelve
    Partida ..> ResultadoRondaDTO : devuelve
    Partida ..> ResultadoPartidaDTO : devuelve
    Partida ..> JugadorRankingDTO : devuelve
    IVista ..> EstadoMesaDTO : muestra
    IVista ..> ResultadoRondaDTO : muestra
    IVista ..> ResultadoPartidaDTO : muestra

    RuntimeException <|-- JugadaInvalidaException
    RuntimeException <|-- RoboInvalidoException
    RuntimeException <|-- NombreEnUsoException

    MainServidor ..> Partida : crea y publica
    MainCliente ..> ControladorDomino : crea
    MainCliente ..> VistaConsola : crea (opción 2)
    MainCliente ..> VistaGrafica : crea (opción 1)
```

### Jugar una ficha (secuencia)

```mermaid
sequenceDiagram
    actor U as Jugador
    participant V as Vista (grafica o consola)
    participant C as ControladorDomino (cliente)
    participant P as Partida (servidor)
    participant M as Mesa
    participant J as Jugador (modelo)
    participant CO as ControladorDomino (cada cliente)

    U->>V: elige ficha (y extremo)
    V->>C: jugarFicha(lado1, lado2, extremo)
    C->>P: jugarFicha(nombre, ficha, extremo) por RMI
    P->>P: valida estado, turno y que tenga la ficha
    P->>M: puedeColocarse / colocarFicha
    P->>J: quitarFicha
    P->>P: avanzarTurno + resolverTurno (pase, bloqueo) o finalizarRonda
    P-->>CO: actualizar(EventoPartida) a todos los observadores
    CO->>P: consultas: turno, puntos, mano, mesa, pozo
    CO->>V: mostrarMarcador, mostrarMesa, mostrarMano
    Note over P,C: si hay error, la excepcion vuelve solo a quien llamo
```

## Cómo ejecutarlo

1. Agregar `LibreriaRMIMVC.jar` al classpath.
2. Ejecutar `MainServidor`, que levanta el servidor en `127.0.0.1:8888`.
3. Ejecutar `MainCliente` una vez por jugador.
