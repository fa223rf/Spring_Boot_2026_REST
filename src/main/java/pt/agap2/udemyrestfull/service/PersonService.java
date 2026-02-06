package pt.agap2.udemyrestfull.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.agap2.udemyrestfull.dto.PersonDTO;
import pt.agap2.udemyrestfull.dto.PersonDTOv2;
import pt.agap2.udemyrestfull.exception.ResourceNotFoundException;
import pt.agap2.udemyrestfull.mapper.PersonMapper;

import static pt.agap2.udemyrestfull.mapper.ObjectMapper.parseListObjects;
import static pt.agap2.udemyrestfull.mapper.ObjectMapper.parseObject;
import pt.agap2.udemyrestfull.model.Person;
import pt.agap2.udemyrestfull.repository.PersonRepository;

@Service
public class PersonService {

	private final Logger logger = LoggerFactory.getLogger(getClass().getName());
	
	@Autowired
	private PersonRepository personRep;
	
	@Autowired
	private PersonMapper personMapper;
	
	public PersonDTO findById(Long id) {
		logger.info("find one person");
		var entity = personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		return parseObject(entity, PersonDTO.class);
	}
	
	public List<PersonDTO> findAll() {
		logger.info("findAll INFO");
		return parseListObjects(personRep.findAll(), PersonDTO.class);
	}
	
	public PersonDTO create(PersonDTO p) {
		logger.info("create person");
		var entity = parseObject(p, Person.class);
		return parseObject(personRep.save(entity), PersonDTO.class);
	}
	
	public PersonDTOv2 create(PersonDTOv2 p) {
		logger.info("create person v2");
		var entity = personMapper.convertDTOtoEntity(p);
		return personMapper.convertEntityToDTO(personRep.save(entity));
	}
	
	public PersonDTO update(PersonDTO p) {
		logger.info("update person");
		Person entity = personRep.findById(p.getId()).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		entity.setFirstName(p.getFirstName());
		entity.setLastName(p.getLastName());
		entity.setAddress(p.getAddress());
		entity.setGender(p.getGender());
		return parseObject(personRep.save(entity), PersonDTO.class);
	}
	
	public void delete(Long id) {
		logger.info("delete person");
		Person del = personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		personRep.delete(del);
	}
}
