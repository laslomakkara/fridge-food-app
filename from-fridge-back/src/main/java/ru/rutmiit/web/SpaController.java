package ru.rutmiit.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class SpaController {

    @RequestMapping({
            "/",
            "/login",
            "/register",
            "/fridge",
            "/store",
            "/favorites",
            "/profile",
            "/admin"
    })
    public String index() {
        return "forward:/index.html";
    }
}