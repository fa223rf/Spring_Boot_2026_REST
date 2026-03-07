package pt.agap2.udemyrestfull.integration;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.EncoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import pt.agap2.udemyrestfull.config.TestConfigs;
import pt.agap2.udemyrestfull.integration.wrappers.PagedPersonModel;
import pt.agap2.udemyrestfull.model.Gender;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonControllerYamlTest extends AbstractIntegrationTest {

	private static RequestSpecification specification;
	private static YamlMapper objectMapper;
	private static PersonDTO person;

	@BeforeAll
	static void setup() {
		objectMapper = new YamlMapper();
		person = mockPerson();
	}
	
	@Test
	@Order(1)
	void create() {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_ERUDIO)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		person = given().config(RestAssuredConfig.config().encoderConfig(EncoderConfig.encoderConfig().encodeContentTypeAs(MediaType.APPLICATION_YAML_VALUE, ContentType.TEXT)))
				.spec(specification)
			.contentType(MediaType.APPLICATION_YAML_VALUE)
			.accept(MediaType.APPLICATION_YAML_VALUE)
			.body(person, objectMapper)
			.when()
			.post()
			.then()
			.statusCode(200)
			.extract()
			.body()
			.as(PersonDTO.class, objectMapper);
		
		assertNotNull(person.getId());
		assertTrue(person.getId() > 0);
		
		assertEquals("Zezinho", person.getFirstName());
		assertEquals("Oliveira", person.getLastName());
		assertEquals("Alguma morada", person.getAddress());
		assertEquals(Gender.Male, person.getGender());
		assertTrue(person.getEnabled());
	}
	
	@Test
	@Order(2)
	void updateTest() {
		person.setAddress("nova morada");
		person = given().config(RestAssuredConfig.config().encoderConfig(EncoderConfig.encoderConfig().encodeContentTypeAs(MediaType.APPLICATION_YAML_VALUE, ContentType.TEXT)))
				.spec(specification)
				.contentType(MediaType.APPLICATION_YAML_VALUE)
				.accept(MediaType.APPLICATION_YAML_VALUE)
				.body(person, objectMapper)
				.when()
				.put()
				.then()
				.statusCode(200)
				.extract()
				.body()
				.as(PersonDTO.class, objectMapper);
			
		assertNotNull(person.getId());
		assertTrue(person.getId() > 0);
		
		assertEquals("Zezinho", person.getFirstName());
		assertEquals("Oliveira", person.getLastName());
		assertEquals("nova morada", person.getAddress());
		assertEquals(Gender.Male, person.getGender());
		assertTrue(person.getEnabled());
	}
	
	@Test
	@Order(3)
	void disabledTest() {
		person = given(specification)
				.accept(MediaType.APPLICATION_YAML_VALUE)
				.pathParam("id", person.getId())
				.when()
				.patch("{id}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_YAML_VALUE)
				.extract()
				.body()
				.as(PersonDTO.class, objectMapper);
		
		assertNotNull(person.getId());
		assertTrue(person.getId() > 0);
		assertEquals("Zezinho", person.getFirstName());
		assertEquals("Oliveira", person.getLastName());
		assertEquals("nova morada", person.getAddress());
		assertEquals(Gender.Male, person.getGender());
		assertFalse(person.getEnabled());
	}
	
	@Test
	@Order(5)
	void deleteTest() {
		given()
		.basePath("/person")
		.port(TestConfigs.SERVER_PORT)
		.pathParam("id", person.getId())
		.when()
		.delete("{id}")
		.then()
		.statusCode(204);
	}
	
	
	@Test
	@Order(4)
	void findById() {
		person = given(specification)
			.accept(MediaType.APPLICATION_YAML_VALUE)
			.pathParam("id", person.getId())
			.when()
			.get("{id}")
			.then()
			.statusCode(200)
			.contentType(MediaType.APPLICATION_YAML_VALUE)
			.extract()
			.body()
			.as(PersonDTO.class, objectMapper);

		assertNotNull(person.getId());
		assertTrue(person.getId() > 0);
		
		assertEquals("Zezinho", person.getFirstName());
		assertEquals("Oliveira", person.getLastName());
		assertEquals("nova morada", person.getAddress());
		assertEquals(Gender.Male, person.getGender());
		assertFalse(person.getEnabled());
	}
	
	
	@Test
	@Order(6)
	void findAll() {
		var response = given(specification)
				.accept(MediaType.APPLICATION_YAML_VALUE)
				.queryParams("page", 0, "size", 10, "direction", "asc")
				.when()
				.get()
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_YAML_VALUE)
				.extract()
				.body()
				.as(PagedPersonModel.class, objectMapper);
		List<PersonDTO> people = response.getContent();
		PersonDTO firstPerson = people.get(0);
		assertNotNull(firstPerson.getId());
		assertEquals("Abbe", firstPerson.getFirstName());
	}
	
	@Test
	@Order(7)
	void findByName() {
		var response = given(specification)
				.accept(MediaType.APPLICATION_YAML_VALUE)
				.pathParam("firstName", "and")
				.queryParams("page", 0, "size", 6, "direction", "asc")
				.when()
				.get("findByName/{firstName}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_YAML_VALUE)
				.extract()
				.body()
				.as(PagedPersonModel.class, objectMapper);
		List<PersonDTO> people = response.getContent();
		PersonDTO firstPerson = people.get(0);
		assertNotNull(firstPerson.getId());
		assertEquals("Anderson", firstPerson.getFirstName());
	}
	
	private static PersonDTO mockPerson() {
		PersonDTO person = new PersonDTO();
		person.setFirstName("Zezinho");
		person.setLastName("Oliveira");
		person.setAddress("Alguma morada");
		person.setGender(Gender.Male);
		person.setEnabled(true);
		return person;
	}
}
