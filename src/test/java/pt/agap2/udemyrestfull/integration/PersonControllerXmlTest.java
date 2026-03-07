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
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.specification.RequestSpecification;
import pt.agap2.udemyrestfull.config.TestConfigs;
import pt.agap2.udemyrestfull.integration.wrappers.PagedPersonModel;
import pt.agap2.udemyrestfull.model.Gender;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PersonControllerXmlTest extends AbstractIntegrationTest {

	private static RequestSpecification specification;
	private static XmlMapper objectMapper;
	private static PersonDTO person;

	@BeforeAll
	static void setup() {
		objectMapper = new XmlMapper();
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
			.contentType(MediaType.APPLICATION_XML_VALUE)
			.accept(MediaType.APPLICATION_XML_VALUE)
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
				.contentType(MediaType.APPLICATION_XML_VALUE)
				.accept(MediaType.APPLICATION_XML_VALUE)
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
				.accept(MediaType.APPLICATION_XML_VALUE)
				.pathParam("id", person.getId())
				.when()
				.patch("{id}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_XML_VALUE)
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
	void findById() throws JsonMappingException, JsonProcessingException {
		var content = given(specification)
			.accept(MediaType.APPLICATION_XML_VALUE)
			.pathParam("id", person.getId())
			.when()
			.get("{id}")
			.then()
			.statusCode(200)
			.contentType(MediaType.APPLICATION_XML_VALUE)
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
	void findAll() throws JsonMappingException, JsonProcessingException {
		var content = given(specification)
				.accept(MediaType.APPLICATION_XML_VALUE)
				.queryParams("page", 0, "size", 10, "direction", "asc")
				.when()
				.get()
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_XML_VALUE)
				.extract()
				.body()
				.asString();
		PagedPersonModel wrapper = objectMapper.readValue(content, PagedPersonModel.class);
		List<PersonDTO> people = wrapper.getContent();
		PersonDTO firstPerson = people.get(0);
		assertNotNull(firstPerson.getId());
		assertEquals("Abbe", firstPerson.getFirstName());
	}
	
	@Test
	@Order(7)
	void findByName() throws JsonMappingException, JsonProcessingException {
		var content = given(specification)
				.accept(MediaType.APPLICATION_XML_VALUE)
				.pathParam("firstName", "and")
				.queryParams("page", 0, "size", 6, "direction", "asc")
				.when()
				.get("findByName/{firstName}")
				.then()
				.statusCode(200)
				.contentType(MediaType.APPLICATION_XML_VALUE)
				.extract()
				.body()
				.asString();
		PagedPersonModel wrapper = objectMapper.readValue(content, PagedPersonModel.class);
		List<PersonDTO> people = wrapper.getContent();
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
