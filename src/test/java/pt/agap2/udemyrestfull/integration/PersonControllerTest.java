package pt.agap2.udemyrestfull.integration;

import static io.restassured.RestAssured.given;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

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
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import pt.agap2.udemyrestfull.config.TestConfigs;
import pt.agap2.udemyrestfull.integration.wrappers.WrapperPersonDTO;
import pt.agap2.udemyrestfull.model.Gender;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonControllerTest extends AbstractIntegrationTest {

	private static RequestSpecification specification;
	private static ObjectMapper objectMapper;
	private static PersonDTO person;

	@BeforeAll
	static void setup() {
		objectMapper = new ObjectMapper();
		objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
		person = mockPerson();
	}
	
	@Test
	@Order(1)
	void create() throws JsonMappingException, JsonProcessingException {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_ERUDIO)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		var content = given(specification)
			.contentType(MediaType.APPLICATION_JSON_VALUE)
			.body(person)
			.when()
			.post()
			.then()
			.statusCode(200)
			.extract()
			.body()
			.asString();
		
		person = objectMapper.readValue(content, PersonDTO.class);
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
	void updateTest() throws JsonMappingException, JsonProcessingException {
		person.setAddress("nova morada");
		var content = given(specification)
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.body(person)
				.when()
				.put()
				.then()
				.statusCode(200)
				.extract()
				.body()
				.asString();
			
		person = objectMapper.readValue(content, PersonDTO.class);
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
	void disabledTest() throws JsonMappingException, JsonProcessingException {
		var content = given(specification)
				.pathParam("id", person.getId())
				.when()
				.patch("{id}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.extract()
				.body()
				.asString();
		
		person = objectMapper.readValue(content, PersonDTO.class);
		
		assertNotNull(person.getId());
		assertTrue(person.getId() > 0);
		assertEquals("Zezinho", person.getFirstName());
		assertEquals("Oliveira", person.getLastName());
		assertEquals("nova morada", person.getAddress());
		assertEquals(Gender.Male, person.getGender());
		assertFalse(person.getEnabled());
	}
	
	@Test
	@Order(7)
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
	void createWithWrongOrigin() throws JsonMappingException, JsonProcessingException {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_SEMERU)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		var content = given(specification)
			.contentType(MediaType.APPLICATION_JSON_VALUE)
			.body(person)
			.when()
			.post()
			.then()
			.statusCode(403)
			.extract()
			.body()
			.asString();
		
		assertEquals("Invalid CORS request", content);
	}
	
	@Test
	@Order(5)
	void findById() throws JsonMappingException, JsonProcessingException {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_LOCALHOST)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		var content = given(specification)
			.pathParam("id", person.getId())
			.when()
			.get("{id}")
			.then()
			.statusCode(200)
			.contentType(MediaType.APPLICATION_JSON_VALUE)
			.extract()
			.body()
			.asString();

		person = objectMapper.readValue(content, PersonDTO.class);
		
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
	void findByIdWithWrongOrigin() throws JsonMappingException, JsonProcessingException {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_SEMERU)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		var content = given(specification)
			.contentType(MediaType.APPLICATION_JSON_VALUE)
			.pathParam("id", person.getId())
			.when()
			.get("{id}")
			.then()
			.statusCode(403)
			.extract()
			.body()
			.asString();

		assertEquals("Invalid CORS request", content);
	}
	
	@Test
	@Order(8)
	void findAll() throws JsonMappingException, JsonProcessingException {
		specification = new RequestSpecBuilder()
				.addHeader(TestConfigs.HEADER_PARAM_ORIGIN, TestConfigs.ORIGIN_LOCALHOST)
				.setBasePath("/person")
				.setPort(TestConfigs.SERVER_PORT)
				.addFilter(new RequestLoggingFilter(LogDetail.ALL))
				.addFilter(new ResponseLoggingFilter(LogDetail.ALL))
				.build();
		var content = given(specification)
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.queryParams("page", 0, "size", 10, "direction", "asc")
				.when()
				.get()
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.extract()
				.body()
				.asString();
		WrapperPersonDTO wrapper = objectMapper.readValue(content, WrapperPersonDTO.class);
		List<PersonDTO> people = wrapper.getEmbedded().getPeople();
		PersonDTO firstPerson = people.get(0);
		assertNotNull(firstPerson.getId());
		assertEquals("Abbe", firstPerson.getFirstName());
	}
	
	@Test
	@Order(9)
	void findByName() throws JsonMappingException, JsonProcessingException {
		var content = given(specification)
				.accept(MediaType.APPLICATION_JSON_VALUE)
				.pathParam("firstName", "and")
				.queryParams("page", 0, "size", 6, "direction", "asc")
				.when()
				.get("findByName/{firstName}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_JSON_VALUE)
				.extract()
				.body()
				.asString();
		WrapperPersonDTO wrapper = objectMapper.readValue(content, WrapperPersonDTO.class);
		List<PersonDTO> people = wrapper.getEmbedded().getPeople();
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
