package pt.agap2.udemyrestfull.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Logger;

import org.springframework.stereotype.Service;

import pt.agap2.udemyrestfull.model.Person;

@Service
public class PersonService {

	private final AtomicLong counter = new AtomicLong();
	private final Logger logger = Logger.getLogger(getClass().getSimpleName());
	
	public Person findById(String id) {
		logger.info("find one person");
		
		return mockPerson(1);
	}
	
	public List<Person> findAll() {
		var people = new ArrayList<Person>();
		for (int i = 0; i < 8; i++)
			people.add(mockPerson(i));
		return people;
	}
	
	public Person create(Person p) {
		logger.info("create person");
		p.setId(counter.incrementAndGet());
		return p;
	}
	
	public Person update(Person p) {
		logger.info("update person");
		return p;
	}
	
	public void delete(String id) {
		logger.info("delete person");
	}

	private Person mockPerson(int i) {
		Person p = new Person();
		p.setId(counter.incrementAndGet());
		p.setFirstName("Francisco " + i);
		p.setLastName("Fernandes " + i);
		p.setAddress("Alguma morada");
		p.setGender("Male");
		return p;
	}
}
