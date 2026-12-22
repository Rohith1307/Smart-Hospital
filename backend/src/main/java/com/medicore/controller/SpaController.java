package com.medicore.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the bundled React app for browser refreshes on workspace routes. */
@Controller
public class SpaController {
    @GetMapping({"/", "/login", "/register", "/register/staff", "/admin/{path}",
            "/patient", "/patient/{path}", "/doctor", "/doctor/{path}",
            "/doctor/patients/{id}", "/nurse", "/nurse/{path}"})
    public String index() {
        return "forward:/index.html";
    }
}
