package pt.agap2.udemyrestfull.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI customOpenAPI() {
		return new OpenAPI().info(new Info()
				.title("REST Api's restfull")
				.version("1.0")
				.description("REST Api's restfull from 0 with Java, spring boot, kubernetes and Docker")
				.termsOfService("https://pub.erudio.com.br")
				.license(new License().name("Apache 2.0").url("https://pub.erudio.com.br")));
	}
}
