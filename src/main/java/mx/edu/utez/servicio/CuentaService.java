package mx.edu.utez.servicio;

import mx.edu.utez.algoritmos.Ordenamiento;
import mx.edu.utez.modelo.TAD_CuentaUsuario;
import org.springframework.stereotype.Service;

@Service
public class CuentaService {

    public static final double FICHAS_GRATIS = 500;
    public static final int MINUTOS_ESPERA = 2;

    private TAD_CuentaUsuario[] cuentas = new TAD_CuentaUsuario[100];
    private int total = 0;
    private int siguienteId = 1;
    private int iniciosDeSesion = 0;
    private ConfiguracionService configuracion;

    public CuentaService(ConfiguracionService configuracion) {
        this.configuracion = configuracion;
        agregar("admin", "admin@marsspins.mx", "admin1234", "admin", configuracion.getSaldoInicial());
    }

    public TAD_CuentaUsuario registrar(String usuario, String correo, String contrasena, String confirmar) {
        if (usuario == null || usuario.isBlank()) {
            throw new MarsSpinsException("Escribe un nombre de usuario");
        }
        if (correo == null || !correo.contains("@") || !correo.contains(".")) {
            throw new MarsSpinsException("Escribe un correo valido");
        }
        if (contrasena == null || contrasena.length() < 8) {
            throw new MarsSpinsException("La contrasena debe tener minimo 8 caracteres");
        }
        if (!contrasena.equals(confirmar)) {
            throw new MarsSpinsException("Las contrasenas no coinciden");
        }
        if (buscar(usuario) != null || buscar(correo) != null) {
            throw new MarsSpinsException("Ese usuario o correo ya esta registrado");
        }
        if (total == cuentas.length) {
            throw new MarsSpinsException("Ya no hay espacio para mas cuentas");
        }
        return agregar(usuario.trim(), correo.trim(), contrasena, "jugador", configuracion.getSaldoInicial());
    }

    private TAD_CuentaUsuario agregar(String usuario, String correo, String contrasena, String rol, double saldo) {
        TAD_CuentaUsuario nueva = new TAD_CuentaUsuario(siguienteId, usuario, correo, contrasena, rol, saldo);
        cuentas[total] = nueva;
        total++;
        siguienteId++;
        return nueva;
    }

    public TAD_CuentaUsuario iniciarSesion(String usuario, String contrasena) {
        TAD_CuentaUsuario cuenta = buscar(usuario);
        if (cuenta == null || !cuenta.validarContrasena(contrasena)) {
            throw new MarsSpinsException("Usuario o contrasena incorrectos");
        }
        if (cuenta.estaSuspendida()) {
            throw new MarsSpinsException("Tu cuenta esta suspendida");
        }
        iniciosDeSesion++;
        return cuenta;
    }

    public TAD_CuentaUsuario buscar(String texto) {
        if (texto == null) {
            return null;
        }
        for (int i = 0; i < total; i++) {
            if (cuentas[i].getNombre().equalsIgnoreCase(texto.trim()) || cuentas[i].getCorreo().equalsIgnoreCase(texto.trim())) {
                return cuentas[i];
            }
        }
        return null;
    }

    public TAD_CuentaUsuario buscarPorId(int id) {
        for (int i = 0; i < total; i++) {
            if (cuentas[i].getIdUsuario() == id) {
                return cuentas[i];
            }
        }
        throw new MarsSpinsException("Esa cuenta no existe");
    }

    public void cambiarSuspension(int id) {
        TAD_CuentaUsuario cuenta = buscarPorId(id);
        if (cuenta.getRol().equals("admin")) {
            throw new MarsSpinsException("No se puede suspender al administrador");
        }
        cuenta.setSuspendida(!cuenta.estaSuspendida());
    }

    public void eliminar(int id) {
        int posicion = -1;
        for (int i = 0; i < total; i++) {
            if (cuentas[i].getIdUsuario() == id) {
                posicion = i;
            }
        }
        if (posicion == -1) {
            throw new MarsSpinsException("Esa cuenta no existe");
        }
        if (cuentas[posicion].getRol().equals("admin")) {
            throw new MarsSpinsException("No se puede eliminar al administrador");
        }
        for (int i = posicion; i < total - 1; i++) {
            cuentas[i] = cuentas[i + 1];
        }
        cuentas[total - 1] = null;
        total--;
    }

    public TAD_CuentaUsuario[] todas() {
        TAD_CuentaUsuario[] lista = new TAD_CuentaUsuario[total];
        for (int i = 0; i < total; i++) {
            lista[i] = cuentas[i];
        }
        return lista;
    }

    public TAD_CuentaUsuario[] ranking() {
        int jugadores = 0;
        for (int i = 0; i < total; i++) {
            if (cuentas[i].getRol().equals("jugador")) {
                jugadores++;
            }
        }
        TAD_CuentaUsuario[] lista = new TAD_CuentaUsuario[jugadores];
        int k = 0;
        for (int i = 0; i < total; i++) {
            if (cuentas[i].getRol().equals("jugador")) {
                lista[k] = cuentas[i];
                k++;
            }
        }
        Ordenamiento.insercionPorSaldo(lista);
        return lista;
    }

    public long segundosParaRecarga(TAD_CuentaUsuario cuenta) {
        long falta = cuenta.getUltimaRecarga() + MINUTOS_ESPERA * 60000L - System.currentTimeMillis();
        if (falta < 0) {
            return 0;
        }
        return falta / 1000 + 1;
    }

    public void recogerFichas(TAD_CuentaUsuario cuenta) {
        if (cuenta.obtenerSaldo() >= 10) {
            throw new MarsSpinsException("Todavia tienes fichas para jugar");
        }
        if (segundosParaRecarga(cuenta) > 0) {
            throw new MarsSpinsException("Todavia no puedes recoger fichas, espera un poco");
        }
        cuenta.recargar(FICHAS_GRATIS);
    }

    public int getIniciosDeSesion() {
        return iniciosDeSesion;
    }
}
