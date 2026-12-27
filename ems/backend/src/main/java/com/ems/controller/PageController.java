package com.ems.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * In the hosted build the React app is served from here. These are its pages, so opening
 * or refreshing one of them must return the app and not a 404.
 */
@Controller
public class PageController {

    @GetMapping({"/login", "/register", "/dashboard", "/employees", "/leave", "/attendance"})
    public String app() {
        return "forward:/index.html";
    }
}
