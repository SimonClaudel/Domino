package ar.edu.unlu.domino.main;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.modelo.Extremo;
import ar.edu.unlu.domino.modelo.Ficha;
import ar.edu.unlu.domino.modelo.IModelo;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;

import java.rmi.RemoteException;
import java.util.Scanner;

public class MainCliente {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Nombre del jugador: ");
        String nombreJugador = scanner.nextLine().trim();

        System.out.print("Puerto local del cliente (ej: 9001 para jugador 1, 9002 para jugador 2): ");
        int puertoCliente = Integer.parseInt(scanner.nextLine().trim());

        String ipCliente = "127.0.0.1";
        String ipServidor = "127.0.0.1";
        int puertoServidor = 8888;

        try {
            ControladorDomino controlador = new ControladorDomino(nombreJugador);
            Cliente cliente = new Cliente(ipCliente, puertoCliente, ipServidor, puertoServidor);
            IControladorRemoto iniciar = cliente.iniciar(controlador);
            controlador.conectar();

            boolean salir = false;
            while (!salir) {
                System.out.println("\n--- MENU [" + nombreJugador + "] ---");
                System.out.println("1. Ver estado actual");
                System.out.println("2. Jugar ficha (lado1 lado2 IZQUIERDA|DERECHA)");
                System.out.println("3. Robar ficha");
                System.out.println("4. Iniciar siguiente ronda");
                System.out.println("0. Salir");
                System.out.print("Elegi una opcion: ");

                String opcion = scanner.nextLine().trim();

                if ("1".equals(opcion)) {
                    controlador.mostrarEstadoActual(null);
                } else if ("2".equals(opcion)) {
                    System.out.print("Escribi lado1 lado2 extremo (ej: 6 4 IZQUIERDA): ");
                    String[] partes = scanner.nextLine().trim().split("\\s+");

                    if (partes.length == 3) {
                        try {
                            int lado1 = Integer.parseInt(partes[0]);
                            int lado2 = Integer.parseInt(partes[1]);
                            Extremo extremo = Extremo.valueOf(partes[2].toUpperCase());
                            Ficha ficha = new Ficha(lado1, lado2);
                            controlador.jugar(ficha, extremo);
                        } catch (NumberFormatException e) {
                            System.out.println("Los lados de la ficha deben ser numeros enteros.");
                        } catch (IllegalArgumentException e) {
                            System.out.println("Extremo o datos de ficha invalidos.");
                        }
                    } else {
                        System.out.println("Formato incorrecto. Ejemplo: 6 4 IZQUIERDA");
                    }
                } else if ("3".equals(opcion)) {
                    controlador.robar();
                } else if ("4".equals(opcion)) {
                    controlador.iniciarSiguienteRonda();
                } else if ("0".equals(opcion)) {
                    salir = true;
                } else {
                    System.out.println("Opcion no valida.");
                }
            }
        } catch (RemoteException e) {
            System.out.println("Error remoto en el cliente: " + e.getMessage());
        } catch (RMIMVCException e) {
            System.out.println("Error del framework en el cliente: " + e.getMessage());
        } catch (RuntimeException e) {
            System.out.println("Error en el cliente: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}