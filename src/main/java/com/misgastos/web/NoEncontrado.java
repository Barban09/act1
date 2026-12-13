package com.misgastos.web;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Provoca una respuesta 404 (se muestra templates/error/404.html). */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NoEncontrado extends RuntimeException {
}
