package pt.agap2.udemyrestfull.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.agap2.udemyrestfull.exception.ResourceNotFoundException;
import pt.agap2.udemyrestfull.model.Person;
import pt.agap2.udemyrestfull.repository.PersonRepository;

@Service
public class PersonService {

	private final Logger logger = LoggerFactory.getLogger(getClass().getName());
	
	@Autowired
	private PersonRepository personRep;
	
	public Person findById(Long id) {
		logger.info("find one person");
		
		return personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
	}
	
	public List<Person> findAll() {
		logger.info("findAll INFO");
		return personRep.findAll();
	}
	
	public Person create(Person p) {
		logger.info("create person");
		return personRep.save(p);
	}
	
	public Person update(Person p) {
		logger.info("update person");
		Person entity = personRep.findById(p.getId()).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		entity.setFirstName(p.getFirstName());
		entity.setLastName(p.getLastName());
		entity.setAddress(p.getAddress());
		entity.setGender(p.getGender());
		return personRep.save(entity);
	}
	
	public void delete(Long id) {
		logger.info("delete person");
		Person del = personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		personRep.delete(del);
	}
}
