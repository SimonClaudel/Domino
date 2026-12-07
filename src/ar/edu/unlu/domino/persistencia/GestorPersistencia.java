package ar.edu.unlu.domino.persistencia;

import ar.edu.unlu.domino.modelo.EstadoPartidaGuardada;
import ar.edu.unlu.domino.modelo.Ranking;

import java.io.*;
import java.nio.file.Path;

public class GestorPersistencia {

    private final String carpetaBase;

    public GestorPersistencia() {
        this("guardados");
    }

    public GestorPersistencia(String carpetaBase) {

        if (carpetaBase == null || carpetaBase.isBlank()) {

            this.carpetaBase = "guardados";

        } else {
            this.carpetaBase = carpetaBase.trim();
        }
    }

    public void guardar(String nombreArchivo, EstadoPartidaGuardada estadoGuardado) throws IOException {

        if (estadoGuardado == null) {
            throw new IllegalArgumentException("El estado a guardar no puede ser nulo.");
        }

        File archivo = resolverArchivo(nombreArchivo);
        File carpetaPadre = archivo.getParentFile();

        if (carpetaPadre != null && !carpetaPadre.exists()) {

            if (!carpetaPadre.mkdirs() && !carpetaPadre.exists()) {
                throw new IOException("No se pudo crear la carpeta de guardado: " + carpetaPadre.getPath());
            }
        }

        try (FileOutputStream fos = new FileOutputStream(archivo);
             ObjectOutputStream oos = new ObjectOutputStream(fos))
        {
            oos.writeObject(estadoGuardado);
            oos.flush();
        }
    }

    public EstadoPartidaGuardada cargar(String nombreArchivo) throws IOException, ClassNotFoundException {

        File archivo = resolverArchivo(nombreArchivo);

        if (!archivo.exists() || !archivo.isFile()) {
            throw new IOException("No existe el archivo guardado: " + archivo.getPath());
        }

        try (FileInputStream fis = new FileInputStream(archivo);
             ObjectInputStream ois = new ObjectInputStream(fis))
        {
            Object obj = ois.readObject();

            if (obj == null) {
                throw new IOException("El archivo guardado esta vacio.");
            }
            if (!(obj instanceof EstadoPartidaGuardada)) {
                throw new IOException("El archivo no contiene un EstadoPartidaGuardada valido.");
            }
            return (EstadoPartidaGuardada) obj;
        }
    }

    public void guardarRanking(Ranking ranking) throws IOException {

        if (ranking == null) {
            throw new IllegalArgumentException("El ranking no puede ser nulo.");
        }

        File archivo = resolverArchivoRanking();
        File carpetaPadre = archivo.getParentFile();

        if (carpetaPadre != null && !carpetaPadre.exists()) {

            if (!carpetaPadre.mkdirs() && !carpetaPadre.exists()) {
                throw new IOException("No se pudo crear la carpeta de ranking: " + carpetaPadre.getPath());
            }
        }

        try (FileOutputStream fos = new FileOutputStream(archivo);
             ObjectOutputStream oos = new ObjectOutputStream(fos))
        {
            oos.writeObject(ranking);
            oos.flush();
        }
    }

    public Ranking cargarRanking() throws IOException, ClassNotFoundException {

        File archivo = new File(carpetaBase, "ranking.dat");

        if (!archivo.exists() || !archivo.isFile()) {
            return new Ranking();
        }

        try (FileInputStream fis = new FileInputStream(archivo);
             ObjectInputStream ois = new ObjectInputStream(fis))
        {
            Object obj = ois.readObject();

            if (obj == null) {
                return new Ranking();
            }
            if (!(obj instanceof Ranking)) {
                throw new IOException("El archivo de ranking no es valido.");
            }
            return (Ranking) obj;
        }
    }

    private File resolverArchivo(String nombreArchivo) throws IOException {

        String nombreLimpio;

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            nombreLimpio = "partida_guardada.dat";

        } else {
            nombreLimpio = new File(nombreArchivo.trim()).getName();

            if (nombreLimpio.isBlank() || ".".equals(nombreLimpio) || "..".equals(nombreLimpio)) {
                nombreLimpio = "partida_guardada.dat";
            }

            if (!nombreLimpio.endsWith(".dat")) {
                nombreLimpio = nombreLimpio + ".dat";
            }
        }

        Path basePath = new File(carpetaBase).toPath().toAbsolutePath().normalize();
        Path destinoPath = basePath.resolve(nombreLimpio).normalize();

        if (!destinoPath.startsWith(basePath) || destinoPath.equals(basePath)) {
            throw new IOException("Ruta de archivo invalida fuera de la carpeta permitida.");
        }
        return destinoPath.toFile();
    }

    private File resolverArchivoRanking() throws IOException {

        Path basePath = new File(carpetaBase).toPath().toAbsolutePath().normalize();
        Path destinoPath = basePath.resolve("ranking.dat").normalize();

        if (!destinoPath.startsWith(basePath) || destinoPath.equals(basePath)) {
            throw new IOException("Ruta de ranking invalida.");
        }

        return destinoPath.toFile();
    }

}
