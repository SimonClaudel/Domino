package ar.edu.unlu.domino.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Pozo implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Ficha> fichas;

    public Pozo() {

        this.fichas = new ArrayList<>();
        inicializarFichas();
        mezclar();
    }

    private void inicializarFichas() {

        for(int i=0; i <= 6; i++){

            for(int j = i; j <= 6; j++){
                fichas.add(new Ficha(i, j));
            }
        }
    }

    private void mezclar() {
        Collections.shuffle(fichas);
    }

    public boolean estaVacio() {
        return fichas.isEmpty();
    }

    public int cantidadFichas() {
        return fichas.size();
    }

    public Ficha robar() throws RoboInvalidoException {

        if (estaVacio()) {
            throw new RoboInvalidoException("No se puede robar una ficha porque el pozo está vacío");
        }
        return fichas.remove(fichas.size() - 1);
    }
}
