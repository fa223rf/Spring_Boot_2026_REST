package pt.agap2.udemyrestfull.integration;

import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;

import pt.agap2.udemyrestfull.config.TestConfigs;

import static io.restassured.RestAssured.*;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
class SwaggerIntegrationTest extends AbstractIntegrationTest {

	@Test
	void shouldDisplaySwaggerUiPage() {
		var content = given()
			.basePath("/swagger-ui/index.html")
			.port(TestConfigs.SERVER_PORT)
			.when()
			.get()
			.then()
			.statusCode(200)
			.extract()
			.body()
			.asString();
		assertTrue(content.contains("Swagger UI"));
	}

}
