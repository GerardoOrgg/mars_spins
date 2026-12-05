package com.marsspins.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ListaEnlazada implements Serializable {
    NodoLista cabeza;
    int tamanio;

    public ListaEnlazada() {
        this.cabeza = null;
        this.tamanio = 0;
    }

    public boolean estaVacia() {
        return this.cabeza == null;
    }

    public void insertarAlInicio(String dato) {
        NodoLista nuevo = new NodoLista(dato);
        nuevo.siguiente = this.cabeza;
        this.cabeza = nuevo;
        this.tamanio++;
    }

    public void insertarAlFinal(String dato) {
        NodoLista nuevo = new NodoLista(dato);
        if (estaVacia()) {
            this.cabeza = nuevo;
        } else {
            NodoLista actual = this.cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }
        this.tamanio++;
    }

    public String eliminarUltimo() {
        if (estaVacia()) {
            return null;
        }
        if (this.cabeza.siguiente == null) {
            String dato = this.cabeza.dato;
            this.cabeza = null;
            this.tamanio--;
            return dato;
        }
        NodoLista actual = this.cabeza;
        while (actual.siguiente.siguiente != null) {
            actual = actual.siguiente;
        }
        String dato = actual.siguiente.dato;
        actual.siguiente = null;
        this.tamanio--;
        return dato;
    }

    public String obtener(int posicion) {
        if (posicion < 0 || posicion >= this.tamanio) {
            return null;
        }
        NodoLista actual = this.cabeza;
        for (int i = 0; i < posicion; i++) {
            actual = actual.siguiente;
        }
        return actual.dato;
    }

    public int getTamanio() {
        return this.tamanio;
    }

    public List<String> aLista() {
        List<String> lista = new ArrayList<>();
        NodoLista actual = this.cabeza;
        while (actual != null) {
            lista.add(actual.dato);
            actual = actual.siguiente;
        }
        return lista;
    }

    public void mostrar() {
        if (estaVacia()) {
            System.out.println("  [La lista esta vacia]");
            return;
        }
        NodoLista actual = this.cabeza;
        int posicion = 1;
        while (actual != null) {
            String etiqueta = actual == this.cabeza ? " (CABEZA)" : "";
            System.out.println("  [" + posicion + "] " + actual.dato + etiqueta);
            actual = actual.siguiente;
            posicion++;
        }
    }
}
