package ar.edu.unlu.domino.main;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.vista.IVista;
import ar.edu.unlu.domino.vista.consola.VistaConsola;
import ar.edu.unlu.domino.vista.grafica.VistaGrafica;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.rmi.RemoteException;

public class MainCliente {

    public static void main(String[] args) {

        String ipCliente = "127.0.0.1";
        String ipServidor = "127.0.0.1";

        int puertoServidor = 8888;
        int puertoCliente;

        try {
            puertoCliente = resolverPuertoCliente(args);
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            System.exit(1);
            return;
        }

        VistaConsola vistaInicial = new VistaConsola();
        ControladorDomino controlador = new ControladorDomino(vistaInicial);
        Cliente cliente = new Cliente(ipCliente, puertoCliente, ipServidor, puertoServidor);

        try {
            IControladorRemoto controladorRemoto = cliente.iniciar(controlador);

            if (controladorRemoto != null) {
                Integer tipoVista = controlador.obtenerTipoVistaPartida();

                if (tipoVista == null) {
                    int opcionElegida = solicitarOpcionVista();
                    tipoVista = controlador.registrarTipoVistaPartida(opcionElegida);
                } else {
                    System.out.println("La partida ya tiene configurada la vista "
                            + (tipoVista == 1 ? "grafica" : "consola")
                            + ". Entrando directamente...");
                }

                IVista vistaDefinitiva = crearVistaPorTipo(tipoVista);
                controlador.setVista(vistaDefinitiva);

                boolean registrado = controlador.registrarJugador();

                if (registrado) {
                    vistaDefinitiva.iniciar();
                } else {
                    System.exit(1);
                }
            } else {
                vistaInicial.mostrarError("No se pudo obtener el controlador remoto al iniciar el cliente.");
                System.exit(1);
            }

        } catch (RemoteException e) {
            vistaInicial.mostrarError("Error remoto en el cliente: " + e.getMessage());
            System.exit(1);

        } catch (RMIMVCException e) {
            vistaInicial.mostrarError("Error del framework en el cliente: " + e.getMessage());
            System.exit(1);

        } catch (RuntimeException e) {
            vistaInicial.mostrarError("Error en el cliente: " + e.getMessage());
            System.exit(1);
        }
    }

    private static int solicitarOpcionVista() {

        System.out.println("Elegi la vista a ejecutar:");
        System.out.println("1. Vista grafica");
        System.out.println("2. Vista consola");
        System.out.print("Opcion: ");

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            String linea = reader.readLine();

            if (linea == null || linea.isBlank()) {
                throw new IllegalArgumentException("La opcion de vista no puede estar vacia.");
            }

            String opcion = linea.trim();

            if ("1".equals(opcion)) {
                return 1;
            } else if ("2".equals(opcion)) {
                return 2;
            } else {
                throw new IllegalArgumentException("Opcion de vista invalida. Debe ser 1 o 2.");
            }

        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer la opcion de vista: " + e.getMessage(), e);
        }
    }

    private static IVista crearVistaPorTipo(int tipoVista) {
        if (tipoVista == 1) {
            return new VistaGrafica();
        } else if (tipoVista == 2) {
            return new VistaConsola();
        } else {
            throw new IllegalArgumentException("Tipo de vista invalido: " + tipoVista);
        }
    }

    private static int resolverPuertoCliente(String[] args) {

        if (args != null && args.length > 0 && args[0] != null && !args[0].isBlank()) {
            return parsearPuerto(args[0].trim());
        }

        System.out.print("Puerto local del cliente (ej: 9001 o 9002): ");

        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
            String linea = reader.readLine();

            if (linea == null || linea.isBlank()) {
                throw new IllegalArgumentException("El puerto no puede estar vacio.");
            }
            return parsearPuerto(linea.trim());

        } catch (IOException e) {
            throw new IllegalArgumentException("No se pudo leer el puerto local: " + e.getMessage(), e);
        }
    }

    private static int parsearPuerto(String textoPuerto) {

        try {

            int puerto = Integer.parseInt(textoPuerto);

            if (puerto < 1024 || puerto > 65535) {
                throw new IllegalArgumentException("El puerto debe estar entre 1024 y 65535.");
            }
            return puerto;

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("El puerto debe ser un numero entero valido.", e);
        }
    }

}