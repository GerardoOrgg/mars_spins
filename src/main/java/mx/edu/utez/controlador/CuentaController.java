package mx.edu.utez.controlador;

import mx.edu.utez.dto.CuentaDTO;
import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.MarsSpinsException;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CuentaController {
    private final CuentaService cuentaService;

    public CuentaController(CuentaService cuentaService) {
        this.cuentaService = cuentaService;
    }

    @PostMapping("/registro")
    public CuentaDTO registrar(@RequestBody Peticiones.Registro datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = cuentaService.registrar(datos.usuario(), datos.correo(), datos.contrasena(), datos.confirmar());
        sesion.setAttribute(Sesion.USUARIO, cuenta.getNombre());
        sesion.setAttribute(Sesion.INICIO, System.currentTimeMillis());
        return responder(cuenta);
    }

    @PostMapping("/login")
    public CuentaDTO login(@RequestBody Peticiones.Login datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = cuentaService.iniciarSesion(datos.usuario(), datos.contrasena());
        sesion.setAttribute(Sesion.USUARIO, cuenta.getNombre());
        sesion.setAttribute(Sesion.INICIO, System.currentTimeMillis());
        sesion.removeAttribute(Sesion.PARTIDA_BLACKJACK);
        return responder(cuenta);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession sesion) {
        sesion.invalidate();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/cuenta")
    public CuentaDTO cuenta(HttpSession sesion) {
        return responder(Sesion.cuentaActual(sesion, cuentaService));
    }

    @PostMapping("/cuenta/fichas")
    public CuentaDTO recogerFichas(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        cuentaService.recogerFichas(cuenta);
        return responder(cuenta);
    }

    @PostMapping("/cuenta/contrasena")
    public CuentaDTO cambiarContrasena(@RequestBody Peticiones.CambioContrasena datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        if (!cuenta.validarContrasena(datos.actual())) {
            throw new MarsSpinsException("Tu contrasena actual no es correcta");
        }
        if (datos.nueva() == null || datos.nueva().length() < 8) {
            throw new MarsSpinsException("La nueva contrasena debe tener minimo 8 caracteres");
        }
        if (!datos.nueva().equals(datos.confirmar())) {
            throw new MarsSpinsException("Las contrasenas no coinciden");
        }
        cuenta.cambiarContrasena(datos.nueva());
        return responder(cuenta);
    }

    private CuentaDTO responder(TAD_CuentaUsuario cuenta) {
        return CuentaDTO.de(cuenta, cuentaService.segundosParaRecarga(cuenta));
    }
}
