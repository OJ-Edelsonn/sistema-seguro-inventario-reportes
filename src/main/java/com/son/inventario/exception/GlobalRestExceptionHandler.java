package com.son.inventario.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.son.inventario.controller.ProductoRestController;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice(assignableTypes = ProductoRestController.class)
public class GlobalRestExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<RespuestaError> manejarProductoNoEncontrado(
            ProductoNoEncontradoException exception,
            HttpServletRequest request) {
        HttpStatus estado = HttpStatus.NOT_FOUND;
        RespuestaError respuesta = new RespuestaError(
                LocalDateTime.now(),
                estado.value(),
                estado.getReasonPhrase(),
                exception.getMessage(),
                request.getRequestURI());

        return ResponseEntity.status(estado).body(respuesta);
    }
}
