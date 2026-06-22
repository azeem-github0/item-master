package com.b2b.itemmaster.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI itemMasterOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Item Master API")
                        .description("B2B eCommerce Item Master Module — manages Products, UOM, HSN Codes, and GST Rates")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("B2B eCommerce Team")
                                .email("support@b2becommerce.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
