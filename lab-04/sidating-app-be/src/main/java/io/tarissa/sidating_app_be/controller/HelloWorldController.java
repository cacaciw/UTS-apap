package io.tarissa.sidating_app_be.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HelloWorldController {
    @GetMapping({"/"})
    public String helloWorld(Model model) {
        model.addAttribute("message", "Hello World from Spring Boot MVC!");
        model.addAttribute("title","Spring Boot MVC Introduction");
        return "hello";
    }

    @GetMapping({"/{name}"})
    public String helloWithParam (@PathVariable String name, Model model) {
        model.addAttribute("message", "Hello " + name + "! from Spring Boot MVC!");
        model.addAttribute("title","Spring Boot MVC Introduction");
        return "hello";
    }
    
} 

