package mx.edu.utez.modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.HexFormat;

public class TAD_CuentaUsuario {

    private int id_usuario;
    private String nombre;
    private String correo;
    private String contrasena;
    private String rol;
    private LocalDate fecha_registro;
    private double saldo_actual;
    private boolean suspendida;
    private long ultimaRecarga;

    public TAD_CuentaUsuario(int id_usuario, String nombre, String correo, String contrasena, String rol, double saldo_inicial) {
        this.id_usuario = id_usuario;
        this.nombre = nombre;
        this.correo = correo;
        this.contrasena = cifrar(contrasena);
        this.rol = rol;
        this.fecha_registro = LocalDate.now();
        this.saldo_actual = saldo_inicial;
        this.suspendida = false;
        this.ultimaRecarga = 0;
    }

    public int getIdUsuario() {
        return id_usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public String getRol() {
        return rol;
    }

    public LocalDate getFechaRegistro() {
        return fecha_registro;
    }

    public double obtenerSaldo() {
        return saldo_actual;
    }

    public boolean estaSuspendida() {
        return suspendida;
    }

    public long getUltimaRecarga() {
        return ultimaRecarga;
    }

    public boolean validarContrasena(String contrasena) {
        return contrasena != null && this.contrasena.equals(cifrar(contrasena));
    }

    public void cambiarContrasena(String nueva) {
        this.contrasena = cifrar(nueva);
    }

    public boolean realizarApuesta(double cantidad) {
        if (cantidad > 0 && cantidad <= saldo_actual) {
            saldo_actual -= cantidad;
            return true;
        }
        return false;
    }

    public void registrarResultado(double ganancia) {
        saldo_actual += ganancia;
    }

    public void recargar(double cantidad) {
        saldo_actual += cantidad;
        ultimaRecarga = System.currentTimeMillis();
    }

    public void setSuspendida(boolean suspendida) {
        this.suspendida = suspendida;
    }

    private static String cifrar(String texto) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
