package ar.edu.unlu.domino.main;

import ar.edu.unlu.domino.controlador.ControladorDomino;
import ar.edu.unlu.domino.vista.IVista;
import ar.edu.unlu.domino.vista.consola.VistaConsola;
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
            System.exit(0);
            return;
        }

        IVista vista = new VistaConsola();
        ControladorDomino controlador = new ControladorDomino(vista);
        Cliente cliente = new Cliente(ipCliente, puertoCliente, ipServidor, puertoServidor);

        try {
            IControladorRemoto controladorRemoto = cliente.iniciar(controlador);

            if (controladorRemoto != null) {
                boolean registrado = controlador.registrarJugador();

                if (registrado) {
                    vista.iniciar();
                } else {
                    System.exit(0);
                }
            } else {

                vista.mostrarError("No se pudo obtener el controlador remoto al iniciar el cliente.");
                System.exit(0);
            }

        } catch (RemoteException e) {
            vista.mostrarError("Error remoto en el cliente: " + e.getMessage());
            System.exit(0);

        } catch (RMIMVCException e) {
            vista.mostrarError("Error del framework en el cliente: " + e.getMessage());
            System.exit(0);

        } catch (RuntimeException e) {
            vista.mostrarError("Error en el cliente: " + e.getMessage());
            System.exit(0);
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