package mx.edu.utez.controlador;

import mx.edu.utez.dto.Peticiones;
import mx.edu.utez.dto.ResultadoDados;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import mx.edu.utez.servicio.ConfiguracionService;
import mx.edu.utez.servicio.CuentaService;
import mx.edu.utez.servicio.HistorialService;
import mx.edu.utez.servicio.DadosService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dados")
public class DadosController {
    private final DadosService dadosService;
    private final CuentaService cuentaService;
    private final HistorialService historialService;
    private final ConfiguracionService configuracion;

    public DadosController(DadosService dadosService, CuentaService cuentaService, HistorialService historialService,
            ConfiguracionService configuracion) {
        this.dadosService = dadosService;
        this.cuentaService = cuentaService;
        this.historialService = historialService;
        this.configuracion = configuracion;
    }

    @GetMapping("/veces")
    public int[] veces() {
        return dadosService.getVecesSalio();
    }

    @PostMapping("/tirar")
    public ResultadoDados tirar(@RequestBody Peticiones.ApuestaDados datos, HttpSession sesion) {
        TAD_CuentaUsuario cuenta = Sesion.cuentaActual(sesion, cuentaService);
        configuracion.validarActivo("dados");
        ResultadoDados resultado = dadosService.tirar(cuenta, datos.apuesta(), datos.monto());
        historialService.registrar(cuenta, "Dados", resultado.apuesta(), resultado.ganancia());
        return resultado;
    }
}
