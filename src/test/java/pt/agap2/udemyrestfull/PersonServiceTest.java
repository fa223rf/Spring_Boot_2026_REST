package pt.agap2.udemyrestfull;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import pt.agap2.udemyrestfull.dto.PersonDTO;
import pt.agap2.udemyrestfull.exception.RequiredObjectIsNullException;
import pt.agap2.udemyrestfull.mocks.MockPerson;
import pt.agap2.udemyrestfull.model.Gender;
import pt.agap2.udemyrestfull.model.Person;
import pt.agap2.udemyrestfull.repository.PersonRepository;
import pt.agap2.udemyrestfull.service.PersonService;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
class PersonServiceTest {
	MockPerson input;

	@Mock
    private PersonRepository personRep;
	
	@InjectMocks
	PersonService service;

	@BeforeEach
	void setUp() {
		input = new MockPerson();
		MockitoAnnotations.openMocks(this);
	}

    @Test
    void findById() {
    	Person person = input.mockEntity(1);
    	when(personRep.findById(1L)).thenReturn(Optional.of(person));
    	var result = service.findById(1L);
    	assertNotNull(result);
    	assertNotNull(result.getId());
    	assertNotNull(result.getLinks());
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("self") && link.getHref().endsWith("/person/1") && link.getType().equals("GET")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("findAll") && link.getHref().endsWith("/person") && link.getType().equals("GET")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("create") && link.getHref().endsWith("/person") && link.getType().equals("POST")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("update") && link.getHref().endsWith("/person") && link.getType().equals("PUT")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("delete") && link.getHref().endsWith("/person/1") && link.getType().equals("DELETE")));
    	assertEquals("First Name Test1", result.getFirstName());
    	assertEquals("Last Name Test1", result.getLastName());
    	assertEquals("Address Test1", result.getAddress());
    	assertEquals(Gender.Female, result.getGender());
    }
    
    @Test
    void create() {
    	Person persisted = input.mockEntity(1);
    	when(personRep.save(any(Person.class))).thenReturn(persisted);
    	PersonDTO dto = input.mockDTO(1);
    	var result = service.create(dto);
    	assertNotNull(result);
    	assertNotNull(result.getId());
    	assertNotNull(result.getLinks());
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("self") && link.getHref().endsWith("/person/1") && link.getType().equals("GET")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("findAll") && link.getHref().endsWith("/person") && link.getType().equals("GET")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("create") && link.getHref().endsWith("/person") && link.getType().equals("POST")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("update") && link.getHref().endsWith("/person") && link.getType().equals("PUT")));
    	assertTrue(result.getLinks().stream().anyMatch(link -> link.getRel().value().equals("delete") && link.getHref().endsWith("/person/1") && link.getType().equals("DELETE")));
    	assertEquals("First Name Test1", result.getFirstName());
    	assertEquals("Last Name Test1", result.getLastName());
    	assertEquals("Address Test1", result.getAddress());
    	assertEquals(Gender.Female, result.getGender());
    }
    
    @Test
    void delete() {
    	Person person = input.mockEntity(1);
    	when(personRep.findById(1L)).thenReturn(Optional.of(person));
    	service.delete(1L);
    	verify(personRep, times(1)).findById(anyLong());
    	verify(personRep, times(1)).delete(any(Person.class));
    	verifyNoMoreInteractions(personRep);
    }
    
    @Test
    void testCreateWithNullPerson() {
    	Exception ex = assertThrows(RequiredObjectIsNullException.class, () -> service.create(null));
    	String expectedMessage = "It is not allowed to persist a null object!";
    	assertTrue(ex.getMessage().contains(expectedMessage));
    }
    
    @Test
    @Disabled("REASON: still under development")
    void findAll() {
    	List<Person> list = input.mockEntityList();
    	when(personRep.findAll()).thenReturn(list);
    	List<PersonDTO> people = new ArrayList<>(); //service.findAll();
    	assertEquals(14, people.size());
    	var personOne = people.get(1);
    	assertNotNull(personOne);
    	assertNotNull(personOne.getId());
    	assertNotNull(personOne.getLinks());
    	assertTrue(personOne.getLinks().stream().anyMatch(link -> link.getRel().value().equals("self") && link.getHref().endsWith("/person/1") && link.getType().equals("GET")));
    	assertTrue(personOne.getLinks().stream().anyMatch(link -> link.getRel().value().equals("findAll") && link.getHref().endsWith("/person") && link.getType().equals("GET")));
    	assertTrue(personOne.getLinks().stream().anyMatch(link -> link.getRel().value().equals("create") && link.getHref().endsWith("/person") && link.getType().equals("POST")));
    	assertTrue(personOne.getLinks().stream().anyMatch(link -> link.getRel().value().equals("update") && link.getHref().endsWith("/person") && link.getType().equals("PUT")));
    	assertTrue(personOne.getLinks().stream().anyMatch(link -> link.getRel().value().equals("delete") && link.getHref().endsWith("/person/1") && link.getType().equals("DELETE")));
    	assertEquals("First Name Test1", personOne.getFirstName());
    	assertEquals("Last Name Test1", personOne.getLastName());
    	assertEquals("Address Test1", personOne.getAddress());
    	assertEquals(Gender.Female, personOne.getGender());
    }
}
