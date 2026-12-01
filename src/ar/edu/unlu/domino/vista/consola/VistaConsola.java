package ar.edu.unlu.domino.vista.consola;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.modelo.Extremo;
import ar.edu.unlu.domino.modelo.Ficha;
import ar.edu.unlu.domino.modelo.dto.EstadoMesaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoPartidaDTO;
import ar.edu.unlu.domino.modelo.dto.ResultadoRondaDTO;
import ar.edu.unlu.domino.vista.IVista;
import java.util.List;
import java.util.Scanner;

public class VistaConsola implements IVista {

    private ControladorDomino controlador;
    private final Scanner scanner;

    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void setControlador(ControladorDomino controlador) {
        this.controlador = controlador;
    }

    @Override
    public String solicitarNombreJugador() {

        System.out.print("Nombre del jugador: ");
        return scanner.nextLine().trim();
    }

    @Override
    public void mostrarMensaje(String mensaje) {

        if (mensaje != null && !mensaje.isBlank()) {
            System.out.println(mensaje);
        }
    }

    @Override
    public void mostrarError(String error) {

        if (error != null && !error.isBlank()) {
            System.out.println("[ERROR] " + error);
        }
    }

    @Override
    public void mostrarMarcador(

            String turnoActual,
            int puntosJugador,
            int cantidadFichasRival,
            int cantidadFichasPozo
    ) {
        System.out.println("\n------------------------------------------");
        System.out.println("Turno de: " + turnoActual);
        System.out.println("Tus puntos: " + puntosJugador);
        System.out.println("Fichas del rival: " + cantidadFichasRival);
        System.out.println("Fichas en el pozo: " + cantidadFichasPozo);
    }

    @Override
    public void mostrarMesa(EstadoMesaDTO estadoMesa) {
        System.out.println("Mesa: " + estadoMesa);
    }

    @Override
    public void mostrarMano(List<Ficha> manoJugador) {

        System.out.println("Tu mano: " + manoJugador);
        System.out.println("------------------------------------------");
    }

    @Override
    public void mostrarFinRonda(ResultadoRondaDTO resultadoRonda) {

        System.out.println("\n*** RONDA TERMINADA ***");
        System.out.println(resultadoRonda);
    }

    @Override
    public void mostrarFinPartida(ResultadoPartidaDTO resultadoPartida) {

        System.out.println("\n*** PARTIDA TERMINADA ***");
        System.out.println(resultadoPartida);
    }

    @Override
    public void iniciar() {

        if (controlador == null) {
            mostrarError("La vista no tiene un controlador asignado.");
            return;
        }

        boolean salir = false;

        while (!salir) {

            String turnoActual = controlador.getTurnoActual();
            System.out.println("\n--- MENU [" + controlador.getNombreJugador() + "] ---");

            if (controlador.esMiTurno()) {
                System.out.println("Estado: ES TU TURNO (Turno de: " + turnoActual + ")");

            } else if (!turnoActual.isBlank()) {
                System.out.println("Estado: Esperando al rival (Turno de: " + turnoActual + ")");

            } else {
                System.out.println("Estado: Entre rondas / esperando inicio (si termino la ronda, se puede iniciar la siguiente)");
            }

            System.out.println("1. Ver estado actual");
            System.out.println("2. Jugar ficha (lado1 lado2 [IZQUIERDA|DERECHA])");
            System.out.println("3. Robar ficha");
            System.out.println("4. Iniciar siguiente ronda");
            System.out.println("5. Guardar partida");
            System.out.println("6. Cargar partida");
            System.out.println("7. Ver Top 5 victorias");
            System.out.println("0. Salir");
            System.out.print("Elegi una opcion: ");

            String opcion = scanner.nextLine().trim();

            if ("1".equals(opcion)) {
                controlador.solicitarEstado();

            } else if ("2".equals(opcion)) {

                System.out.print("Escribi lado1 lado2 [IZQUIERDA|DERECHA]: ");
                String[] partes = scanner.nextLine().trim().split("\\s+");

                if (partes.length == 2 || partes.length == 3) {

                    int lado1;
                    int lado2;

                    try {

                        lado1 = Integer.parseInt(partes[0]);
                        lado2 = Integer.parseInt(partes[1]);

                    } catch (NumberFormatException e) {

                        mostrarError("Los lados de la ficha deben ser numeros enteros.");
                        continue;
                    }

                    Extremo extremo = null;

                    if (partes.length == 3) {
                        try {
                            extremo = Extremo.valueOf(partes[2].toUpperCase());

                        } catch (IllegalArgumentException e) {

                            mostrarError("Extremo invalido. Usa IZQUIERDA o DERECHA.");
                            continue;
                        }
                    }

                    controlador.jugarFicha(lado1, lado2, extremo);

                } else {
                    mostrarError("Formato incorrecto. Ejemplo: 6 4 IZQUIERDA (o 2 4 para abrir)");
                }

            } else if ("3".equals(opcion)) {
                controlador.robarFicha();

            } else if ("4".equals(opcion)) {
                controlador.iniciarSiguienteRonda();

            } else if ("5".equals(opcion)) {

                System.out.print("Nombre del archivo para guardar (Enter para usar el de por defecto): ");
                String nombreArchivo = scanner.nextLine().trim();
                controlador.guardarPartida(nombreArchivo);

            } else if ("6".equals(opcion)) {

                System.out.print("Nombre del archivo a cargar (Enter para usar el de por defecto): ");
                String nombreArchivo = scanner.nextLine().trim();
                controlador.cargarPartida(nombreArchivo);

            } else if ("7".equals(opcion)) {
                controlador.mostrarTop5();

            } else if ("0".equals(opcion)) {

                salir = true;
                mostrarMensaje("Saliendo del juego...");
                scanner.close();
                System.exit(0);

            } else {
                mostrarError("Opcion no valida.");
            }
        }
    }

}
