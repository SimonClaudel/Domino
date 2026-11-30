package ar.edu.unlu.domino.modelo;

import java.io.Serializable;
import java.util.Objects;

public class Ficha implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int ladoIzquierdo;
    private final int ladoDerecho;

    public Ficha(int ladoIzquierdo, int ladoDerecho) {

        validarValor(ladoIzquierdo);
        validarValor(ladoDerecho);

        this.ladoIzquierdo = ladoIzquierdo;
        this.ladoDerecho = ladoDerecho;
    }

    private void validarValor(int valor) {

        if (valor < 0 || valor > 6) {
            throw new IllegalArgumentException("El valor de la ficha debe estar entre 0 y 6: " + valor);
        }
    }

    public int getLadoIzquierdo() {
        return ladoIzquierdo;
    }

    public int getLadoDerecho() {
        return ladoDerecho;
    }

    public int getPuntos(){
        return ladoIzquierdo + ladoDerecho;
    }

    public boolean esDoble(){
        return ladoIzquierdo == ladoDerecho;
    }

    public boolean contieneValor(int valor){
        return ladoIzquierdo == valor || ladoDerecho == valor;
    }

    public Ficha invertida(){
        return new Ficha(ladoDerecho, ladoIzquierdo);
    } //ficha nueva, sin modificar la original

    @Override
    public boolean equals(Object obj) {

        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;

        Ficha otraFicha = (Ficha) obj;

        boolean mismaOrientacion = this.ladoIzquierdo == otraFicha.ladoIzquierdo && this.ladoDerecho == otraFicha.ladoDerecho;
        boolean invertida = this.ladoIzquierdo == otraFicha.ladoDerecho && this.ladoDerecho == otraFicha.ladoIzquierdo;

        return mismaOrientacion || invertida;
    }

    @Override
    public int hashCode() {

        int menor = Math.min(ladoIzquierdo, ladoDerecho); // ambos menores van a ser el mismo
        int mayor = Math.max(ladoIzquierdo, ladoDerecho); // ambos mayores van a ser el mismo

        return Objects.hash(menor, mayor);
    }

    @Override
    public String toString() {
        return "[" + ladoIzquierdo + "|" + ladoDerecho + "]";
    } // comodidad para leer la ficha
}
