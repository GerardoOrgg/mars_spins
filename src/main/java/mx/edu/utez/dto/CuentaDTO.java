package mx.edu.utez.dto;

import mx.edu.utez.modelo.TAD_CuentaUsuario;

public record CuentaDTO(int id, String nombre, String correo, String rol, String fechaRegistro, double saldo, long esperaFichas) {

    public static CuentaDTO de(TAD_CuentaUsuario cuenta, long esperaFichas) {
        return new CuentaDTO(cuenta.getIdUsuario(), cuenta.getNombre(), cuenta.getCorreo(), cuenta.getRol(),
                cuenta.getFechaRegistro().toString(), cuenta.obtenerSaldo(), esperaFichas);
    }
}
