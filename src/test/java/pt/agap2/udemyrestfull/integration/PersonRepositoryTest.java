package pt.agap2.udemyrestfull.integration;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import pt.agap2.udemyrestfull.model.Person;
import pt.agap2.udemyrestfull.repository.PersonRepository;

@ExtendWith(SpringExtension.class)
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class PersonRepositoryTest extends AbstractIntegrationTest {

	@Autowired
	private PersonRepository repository;
	private static Person person;

	@BeforeAll
	static void setUp() {
		person = new Person();
	}
	
	@Test
	@Order(1)
	void findPeopleByName() {
		Pageable pageable = PageRequest.of(0, 4, Sort.by(Sort.Direction.ASC, "firstName"));
		person = repository.findPeopleByName("and", pageable).getContent().get(0);
		assertNotNull(person.getId());
	}
	
	@Test
	@Order(2)
	void disablePerson() {
		repository.disablePerson(person.getId());
		person = repository.findById(person.getId()).get();
		assertFalse(person.getEnabled());
	}
}
