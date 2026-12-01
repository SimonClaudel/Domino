package ar.edu.unlu.domino.main;

import ar.edu.unlu.domino.modelo.Partida;
import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;

import java.rmi.RemoteException;

public class MainServidor {

    public static void main(String[] args) {

        String ipServidor = "127.0.0.1";
        int puertoServidor = 8888;

        try {

            Partida partida = new Partida();
            Servidor servidor = new Servidor(ipServidor, puertoServidor);

            servidor.iniciar(partida);
            System.out.println("Servidor de Domino iniciado en " + ipServidor + ":" + puertoServidor);

        } catch (RemoteException e) {
            System.out.println("[ERROR] Error remoto al iniciar el servidor: " + e.getMessage());

        } catch (RMIMVCException e) {
            System.out.println("[ERROR] Error del framework al iniciar el servidor: " + e.getMessage());

        } catch (RuntimeException e) {
            System.out.println("[ERROR] Error al inicializar el servidor: " + e.getMessage());
        }
    }

}
