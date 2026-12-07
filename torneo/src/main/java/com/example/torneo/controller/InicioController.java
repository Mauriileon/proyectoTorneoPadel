package com.example.torneo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// Envía la ruta raíz a la pantalla principal de torneos.
@Controller
public class InicioController {

    @GetMapping("/")
    public String inicio() {
        return "redirect:/torneos";
    }
}
