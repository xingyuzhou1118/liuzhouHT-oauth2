package com.example.resourceserver.config;


import cn.dev33.satoken.util.SaResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ConfigController {

    @Autowired
    private FrontendConfig frontendConfig;

    @GetMapping("/config")
    public SaResult getConfig() {
        Map<String, Object> data = new HashMap<>();
        data.put("frontend", frontendConfig);
        return SaResult.ok().setData(data);
    }
}
