# Dominó

Dominó para 2 jugadores en red, hecho en Java con el patrón **MVC** y la librería **RMI-MVC** (`LibreriaRMIMVC.jar`).
La partida se juega a **100 puntos**.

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
        +hayJugadaPosible(String nombre) boolean
        +manoJugador(String nombre) List~Ficha~
        +estadoMesa() EstadoMesaDTO
        +turnoDeQuien() String
        +puntosDeJugador(String nombre) int
        +cantidadFichasRival(String nombre) int
        +cantidadFichasPozo() int
        +resultadoRonda() ResultadoRondaDTO
        +resultadoPartida() ResultadoPartidaDTO
        +hayRondaEnCurso() boolean
    }

    class Partida {
        -int MAX_JUGADORES = 2$
        -int puntajeObjetivo = 100
        -List~Jugador~ jugadores
        -int indiceMano
        -int indiceTurno
        -boolean esPrimeraRonda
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
        +getGanadorPartida() Jugador
        +getJugadorActual() Jugador
        +estaPartidaTerminada() boolean
    }

    class Jugador {
        -String nombre
        -List~Ficha~ mano
        -int puntosAcumulados
        +hayJugadaPosible(Mesa mesa) boolean
        +recibirFicha(Ficha ficha) void
        +quitarFicha(Ficha ficha) void
        +tieneFicha(Ficha ficha) boolean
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
    Pozo "1" *-- "0..28" Ficha
    Mesa "1" o-- "0..28" Ficha
    Jugador "1" o-- "0..*" Ficha : mano
    Partida --> EstadoPartida
    Partida --> MotivoFinRonda
    Mesa ..> Extremo
```

### Arquitectura MVC + RMI, DTOs y excepciones

```mermaid
classDiagram
    direction TB

    class IObservableRemoto {
        <<interface>>
    }
    class ObservableRemoto {
        <<abstract>>
        +notificarObservadores(Object cambio) void
    }
    class IControladorRemoto {
        <<interface>>
        +setModeloRemoto(T modelo) void
        +actualizar(IObservableRemoto modelo, Object cambio) void
    }

    class IModelo {
        <<interface>>
    }
    class Partida

    class ControladorDomino {
        -IModelo modelo
        -IVista vista
        -String nombreJugador
        +registrarJugador() boolean
        +solicitarEstado() void
        +jugarFicha(int lado1, int lado2, Extremo extremo) void
        +robarFicha() void
        +iniciarSiguienteRonda() void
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
    class VistaGrafica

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

    class RuntimeException
    class JugadaInvalidaException
    class RoboInvalidoException
    class NombreEnUsoException

    class MainServidor {
        +main(String[] args)$ void
    }
    class MainCliente {
        +main(String[] args)$ void
    }

    IObservableRemoto <|-- IModelo
    IObservableRemoto <|.. ObservableRemoto
    ObservableRemoto <|-- Partida
    IModelo <|.. Partida
    IControladorRemoto <|.. ControladorDomino
    IVista <|.. VistaConsola

    ControladorDomino --> IModelo : usa (RMI)
    ControladorDomino --> IVista : usa
    VistaConsola --> ControladorDomino : acciones del usuario
    IVista ..> EstadoMesaDTO : muestra
    IVista ..> ResultadoRondaDTO : muestra
    IVista ..> ResultadoPartidaDTO : muestra
    Partida ..> EventoPartida : notifica
    Partida ..> EstadoMesaDTO : devuelve
    Partida ..> ResultadoRondaDTO : devuelve
    Partida ..> ResultadoPartidaDTO : devuelve

    RuntimeException <|-- JugadaInvalidaException
    RuntimeException <|-- RoboInvalidoException
    RuntimeException <|-- NombreEnUsoException

    MainServidor ..> Partida : crea
    MainCliente ..> ControladorDomino : crea
    MainCliente ..> VistaConsola : crea
```

> `VistaGrafica` y `Ranking` todavía están vacías. `VistaConsola` ya implementa `IVista`; `VistaGrafica` lo va a implementar más adelante.

## Cómo ejecutarlo

1. Agregar `LibreriaRMIMVC.jar` al classpath.
2. Ejecutar `MainServidor`, que levanta el servidor en `127.0.0.1:8888`.
3. Ejecutar `MainCliente` dos veces, una por jugador, con puertos distintos (por ejemplo `9001` y `9002`). El puerto se puede pasar como argumento o ingresarlo por consola.
4. En cada consola, ingresar el nombre del jugador y usar el menú de `VistaConsola`: ver estado actual, jugar ficha (`lado1 lado2 IZQUIERDA|DERECHA`), robar ficha, iniciar siguiente ronda y salir.
