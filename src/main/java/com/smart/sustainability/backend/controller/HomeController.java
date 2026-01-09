package com.smart.sustainability.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Reindirizza automaticamente alla dashboard
        // Così se la prof clicca "http://localhost:8080" da Docker, finisce nel posto
        // giusto
        return "redirect:/dashboard.html";
    }
}
