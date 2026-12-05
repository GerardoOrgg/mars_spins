package com.marsspins.modelo;

import java.io.Serializable;

public class NodoLista implements Serializable {
    String dato;
    NodoLista siguiente;

    public NodoLista(String dato) {
        this.dato = dato;
        this.siguiente = null;
    }
}
