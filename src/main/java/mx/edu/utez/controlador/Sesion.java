package mx.edu.utez.controlador;

import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.MarsSpinsException;
import mx.edu.utez.servicio.NoAutenticadoException;
import jakarta.servlet.http.HttpSession;

class Sesion {

    static final String USUARIO = "usuario";
    static final String PARTIDA_BLACKJACK = "partidaBlackjack";
    static final String INICIO = "inicio";

    static TAD_CuentaUsuario cuentaActual(HttpSession sesion, CuentaService cuentaService) {
        TAD_CuentaUsuario cuenta = cuentaService.buscar((String) sesion.getAttribute(USUARIO));
        if (cuenta == null || cuenta.estaSuspendida()) {
            throw new NoAutenticadoException();
        }
        return cuenta;
    }

    static TAD_CuentaUsuario adminActual(HttpSession sesion, CuentaService cuentaService) {
        TAD_CuentaUsuario cuenta = cuentaActual(sesion, cuentaService);
        if (!cuenta.getRol().equals("admin")) {
            throw new MarsSpinsException("Solo el administrador puede entrar aqui");
        }
        return cuenta;
    }
}
