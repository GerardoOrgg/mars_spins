package mx.edu.utez.controlador;

import mx.edu.utez.dto.EstadoBlackjack;
import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.modelo.PartidaBlackjack;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.BlackjackService;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import mx.edu.utez.servicio.MarsSpinsException;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blackjack")
public class BlackjackController {

    private final BlackjackService blackjackService;
    private final CuentaService cuentaService;
    private final HistorialService historialService;
    private final ConfiguracionService configuracion;

    public BlackjackController(BlackjackService blackjackService, CuentaService cuentaService, HistorialService historialService,
            ConfiguracionService configuracion) {
        this.blackjackService = blackjackService;
        this.cuentaService = cuentaService;
        this.historialService = historialService;
        this.configuracion = configuracion;
    }

    @GetMapping("/estado")
    public EstadoBlackjack estado(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        return EstadoBlackjack.de(partida(sesion), cuenta.obtenerSaldo());
    }

    @PostMapping("/iniciar")
    public EstadoBlackjack iniciar(@RequestBody Peticiones.Apuesta datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        configuracion.validarActivo("blackjack");
        PartidaBlackjack actual = partida(sesion);
        if (actual != null && !actual.terminada) {
            throw new MarsSpinsException("Termina la mano actual antes de repartir otra");
        }
        PartidaBlackjack nueva = blackjackService.iniciar(cuenta, datos.monto());
        sesion.setAttribute(Sesion.PARTIDA_BLACKJACK, nueva);
        return responder(nueva, cuenta);
    }

    @PostMapping("/pedir")
    public EstadoBlackjack pedir(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        blackjackService.pedir(partida(sesion), cuenta);
        return responder(partida(sesion), cuenta);
    }

    @PostMapping("/plantarse")
    public EstadoBlackjack plantarse(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        blackjackService.plantarse(partida(sesion), cuenta);
        return responder(partida(sesion), cuenta);
    }

    @PostMapping("/doblar")
    public EstadoBlackjack doblar(HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        blackjackService.doblar(partida(sesion), cuenta);
        return responder(partida(sesion), cuenta);
    }

    private EstadoBlackjack responder(PartidaBlackjack partida, TAD_CuentaUsuario cuenta) {
        if (partida.terminada) {
            historialService.registrar(cuenta, "Blackjack", partida.apuesta, partida.pago);
        }
        return EstadoBlackjack.de(partida, cuenta.obtenerSaldo());
    }

    private PartidaBlackjack partida(HttpSession sesion) {
        return (PartidaBlackjack) sesion.getAttribute(Sesion.PARTIDA_BLACKJACK);
    }
}
