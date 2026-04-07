package com.backandwhite;

import com.backandwhite.common.configuration.annotation.EnableCoreApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableCoreApplication
@OpenAPIDefinition(info = @Info(title = "User Detail Service API", version = "1.0", description = "Profiles, Addresses, Payment Methods, Favorites, Notification Preferences, Customers"))
public class MicUserdetailserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MicUserdetailserviceApplication.class, args);
    }
}
