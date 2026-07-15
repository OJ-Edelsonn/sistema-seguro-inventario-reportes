package com.son.inventario.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import com.son.inventario.controller.ProductoController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice(assignableTypes = ProductoController.class)
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ModelAndView manejarProductoNoEncontrado(
            ProductoNoEncontradoException exception,
            HttpServletRequest request,
            HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());

        ModelAndView vista = new ModelAndView("error/404");
        vista.addObject("mensaje", exception.getMessage());
        vista.addObject("ruta", request.getRequestURI());
        return vista;
    }
}
