package mx.edu.utez.controlador;

import mx.edu.utez.servicio.MarsSpinsException;
import mx.edu.utez.servicio.NoAutenticadoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ManejadorErrores {

    public record Error(String error) {}

    @ExceptionHandler(MarsSpinsException.class)
    public ResponseEntity<Error> reglas(MarsSpinsException e) {
        return ResponseEntity.badRequest().body(new Error(e.getMessage()));
    }

    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<Error> sinSesion(NoAutenticadoException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new Error("Inicia sesion"));
    }
}
