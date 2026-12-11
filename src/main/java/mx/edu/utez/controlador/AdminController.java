package mx.edu.utez.controlador;

import mx.edu.utez.dto.Admin;
import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final CuentaService cuentaService;
    private final HistorialService historialService;
    private final ConfiguracionService configuracion;

    public AdminController(CuentaService cuentaService, HistorialService historialService, ConfiguracionService configuracion) {
        this.cuentaService = cuentaService;
        this.historialService = historialService;
        this.configuracion = configuracion;
    }

    @GetMapping("/usuarios")
    public Admin.Usuario[] usuarios(HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        TAD_CuentaUsuario[] cuentas = cuentaService.todas();
        Admin.Usuario[] lista = new Admin.Usuario[cuentas.length];
        for (int i = 0; i < cuentas.length; i++) {
            TAD_CuentaUsuario c = cuentas[i];
            lista[i] = new Admin.Usuario(c.getIdUsuario(), c.getNombre(), c.getCorreo(), c.getRol(),
                    c.getFechaRegistro().toString(), c.obtenerSaldo(), c.estaSuspendida(), historialService.contarDe(c));
        }
        return lista;
    }

    @PostMapping("/suspender")
    public Admin.Usuario[] suspender(@RequestBody Peticiones.Id datos, HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        cuentaService.cambiarSuspension(datos.id());
        return usuarios(sesion);
    }

    @PostMapping("/eliminar")
    public Admin.Usuario[] eliminar(@RequestBody Peticiones.Id datos, HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        cuentaService.eliminar(datos.id());
        return usuarios(sesion);
    }

    @GetMapping("/configuracion")
    public Admin.Configuracion configuracion(HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        return new Admin.Configuracion(configuracion.getSaldoInicial(), configuracion.getJuegos(), configuracion.getActivos());
    }

    @PostMapping("/saldo-inicial")
    public Admin.Configuracion saldoInicial(@RequestBody Peticiones.SaldoInicial datos, HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        configuracion.cambiarSaldoInicial(datos.monto());
        return configuracion(sesion);
    }

    @PostMapping("/juego")
    public Admin.Configuracion juego(@RequestBody Peticiones.Juego datos, HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        configuracion.cambiarJuego(datos.juego());
        return configuracion(sesion);
    }

    @GetMapping("/reportes")
    public Admin.Reporte reportes(HttpSession sesion) {
        Sesion.adminActual(sesion, cuentaService);
        TAD_CuentaUsuario[] cuentas = cuentaService.todas();
        int suspendidos = 0;
        for (TAD_CuentaUsuario c : cuentas) {
            if (c.estaSuspendida()) {
                suspendidos++;
            }
        }
        String[] juegos = {"Ruleta", "Blackjack", "Tragamonedas", "Dados"};
        double[] t = historialService.totalesGenerales();
        return new Admin.Reporte(cuentas.length, suspendidos, cuentaService.getIniciosDeSesion(), (int) t[0], t[1], t[2],
                juegos, historialService.partidasPorJuego(juegos));
    }
}
