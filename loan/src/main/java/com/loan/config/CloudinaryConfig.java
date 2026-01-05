package com.loan.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", "dxnstu6zf");
        config.put("api_key", "812156893628575");
        config.put("api_secret", "BP3N9er3A8t0QJDKFVAtcCADrmQ");
        return new Cloudinary(config);
    }
}




