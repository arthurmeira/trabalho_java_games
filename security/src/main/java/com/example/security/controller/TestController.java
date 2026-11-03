package com.example.security.controller;

import com.example.security.doc.TestControllerDoc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController implements TestControllerDoc {

    @GetMapping
    public String test() {
        return "Testando segurança";
    }

}
