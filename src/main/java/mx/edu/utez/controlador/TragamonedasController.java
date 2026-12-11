package mx.edu.utez.controlador;

import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.dto.ResultadoTragamonedas;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import mx.edu.utez.servicio.TragamonedasService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tragamonedas")
public class TragamonedasController {
    private final TragamonedasService tragamonedasService;
    private final CuentaService cuentaService;
    private final HistorialService historialService;
    private final ConfiguracionService configuracion;

    public TragamonedasController(TragamonedasService tragamonedasService, CuentaService cuentaService, HistorialService historialService,
            ConfiguracionService configuracion) {
        this.tragamonedasService = tragamonedasService;
        this.cuentaService = cuentaService;
        this.historialService = historialService;
        this.configuracion = configuracion;
    }

    @GetMapping("/simbolos")
    public String[] simbolos() {
        return tragamonedasService.getSimbolos();
    }

    @GetMapping("/pagos")
    public int[] pagos() {
        return tragamonedasService.getPagos();
    }

    @PostMapping("/jugar")
    public ResultadoTragamonedas jugar(@RequestBody Peticiones.Apuesta datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        configuracion.validarActivo("tragamonedas");
        ResultadoTragamonedas resultado = tragamonedasService.jugar(cuenta, datos.monto());
        historialService.registrar(cuenta, "Tragamonedas", resultado.apuesta(), resultado.ganancia());
        return resultado;
    }
}
