package com.example.resourceserver.controller;

import com.example.resourceserver.config.FrontendConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@RestController
public class RedirectController {

    @Autowired
    private FrontendConfig frontendConfig;

    @GetMapping("/local-logout")
    public void redirectToClientLogout(HttpServletResponse response) throws IOException {
        response.sendRedirect(frontendConfig.getClientBaseUrl() + "/logout");
    }

}
