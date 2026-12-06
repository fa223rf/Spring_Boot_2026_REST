package pt.agap2.udemyrestfull.service;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static pt.agap2.udemyrestfull.mapper.ObjectMapper.parseObject;

import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import pt.agap2.udemyrestfull.controllers.PersonController;
import pt.agap2.udemyrestfull.dto.PersonDTO;
import pt.agap2.udemyrestfull.exception.BadRequestException;
import pt.agap2.udemyrestfull.exception.FileStorageException;
import pt.agap2.udemyrestfull.exception.RequiredObjectIsNullException;
import pt.agap2.udemyrestfull.exception.ResourceNotFoundException;
import pt.agap2.udemyrestfull.exporter.FileExporter;
import pt.agap2.udemyrestfull.exporter.FileExporterFactory;
import pt.agap2.udemyrestfull.importer.FileImport;
import pt.agap2.udemyrestfull.importer.FileImportFactory;
import pt.agap2.udemyrestfull.model.Person;
import pt.agap2.udemyrestfull.repository.PersonRepository;

@Service
public class PersonService {

	private final Logger logger = LoggerFactory.getLogger(getClass().getName());
	
	@Autowired
	private PersonRepository personRep;
	
	@Autowired
	private PagedResourcesAssembler<PersonDTO> assembler;
	
	@Autowired
	private FileImportFactory importer;
	
	@Autowired
	private FileExporterFactory exporter;
	
	public PersonDTO findById(Long id) {
		logger.info("find one person");
		var entity = personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		var dto =  parseObject(entity, PersonDTO.class);
		addHateoasLinks(dto);
		return dto;
	}

	public PagedModel<EntityModel<PersonDTO>> findAll(Pageable pageable) {
		logger.info("find all people");
		var page = personRep.findAll(pageable);
		Page<PersonDTO> pagePersonDto = page.map(person -> {
			var dto = parseObject(person, PersonDTO.class);
			addHateoasLinks(dto);
			return dto; 
		});
		Link findAllLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(PersonController.class)
				.findAll(pageable.getPageNumber(), pageable.getPageSize(), String.valueOf(pageable.getSort()))).withSelfRel();
		
		return assembler.toModel(pagePersonDto, findAllLink);
	}
	
	public PagedModel<EntityModel<PersonDTO>> findByName(String firstName, Pageable pageable) {
		logger.info("find by name");
		var page = personRep.findPeopleByName(firstName, pageable);
		Page<PersonDTO> pagePersonDto = page.map(person -> {
			var dto = parseObject(person, PersonDTO.class);
			addHateoasLinks(dto);
			return dto; 
		});
		Link findAllLink = WebMvcLinkBuilder.linkTo(WebMvcLinkBuilder.methodOn(PersonController.class)
				.findByName(firstName, pageable.getPageNumber(), pageable.getPageSize(), String.valueOf(pageable.getSort()))).withSelfRel();
		
		return assembler.toModel(pagePersonDto, findAllLink);
	}
	
	public PersonDTO create(PersonDTO p) {
		if (p == null)
			throw new RequiredObjectIsNullException();
		logger.info("create person");
		var entity = parseObject(p, Person.class);
		var dto = parseObject(personRep.save(entity), PersonDTO.class);
		addHateoasLinks(dto);
		return dto;
	}
	
	public PersonDTO update(PersonDTO p) {
		if (p == null)
			throw new RequiredObjectIsNullException();
		logger.info("update person");
		Person entity = personRep.findById(p.getId()).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		entity.setFirstName(p.getFirstName());
		entity.setLastName(p.getLastName());
		entity.setAddress(p.getAddress());
		entity.setGender(p.getGender());
		var dto = parseObject(personRep.save(entity), PersonDTO.class);
		addHateoasLinks(dto);
		return dto;
	}
	
	public void delete(Long id) {
		logger.info("delete person");
		Person del = personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		personRep.delete(del);
	}
	
	@Transactional
	public PersonDTO disablePerson(Long id) {
		logger.info("disabled person");
		personRep.findById(id).orElseThrow(() -> new ResourceNotFoundException("Id não encontrado!"));
		personRep.disablePerson(id);
		var entity = personRep.findById(id).get();
		var dto = parseObject(entity, PersonDTO.class);
		addHateoasLinks(dto);
		return dto;
	}
	
	public List<PersonDTO> massCreation(MultipartFile file) {
		logger.info("Import people from file");
		if (file.isEmpty())
			throw new BadRequestException("Indique um ficheiro válido.");
		try (InputStream is = file.getInputStream()) {
			String filename = Optional.ofNullable(file.getOriginalFilename()).orElseThrow(() -> new BadRequestException("Nome ficheiro inválido"));
			FileImport importer = this.importer.getImporter(filename);
			List<Person> entities = importer.importFile(is).stream().map(dto -> personRep.save(parseObject(dto, Person.class))).toList();
			return entities.stream().map(entity -> {
				var dto = parseObject(entity, PersonDTO.class);
				addHateoasLinks(dto);
				return dto;
			}).toList();
		} catch (Exception e) {
			throw new FileStorageException("Erro ao processar ficheiro");
		}
	}
	
	public Resource export(Pageable pageable, String acceptHeader) {
		logger.info("Export a people page");
		var page = personRep.findAll(pageable);
		List<PersonDTO> listPersonDto = page.map(person -> parseObject(person, PersonDTO.class)).getContent();
		FileExporter fileExpo = exporter.getExporter(acceptHeader);
		try {
			return fileExpo.exportFile(listPersonDto);
		} catch (Exception e) {
			throw new RuntimeException("Erro ao exportar ficheiro!", e);
		}
	}
	
	private void addHateoasLinks(PersonDTO dto) {
		dto.add(linkTo(methodOn(PersonController.class).obterPessoa(dto.getId())).withSelfRel().withType("GET"));
		dto.add(linkTo(methodOn(PersonController.class).findAll(0, 12, "asc")).withRel("findAll").withType("GET"));
		dto.add(linkTo(methodOn(PersonController.class).findByName("", 0, 12, "asc")).withRel("findByName").withType("GET"));
		dto.add(linkTo(methodOn(PersonController.class).create(dto)).withRel("create").withType("POST"));
		dto.add(linkTo(methodOn(PersonController.class)).slash("massiveCreation").withRel("massiveCreation").withType("POST"));
		dto.add(linkTo(methodOn(PersonController.class).update(dto)).withRel("update").withType("PUT"));
		dto.add(linkTo(methodOn(PersonController.class).delete(dto.getId())).withRel("delete").withType("DELETE"));
		dto.add(linkTo(methodOn(PersonController.class).disablePerson(dto.getId())).withRel("disablePerson").withType("PATCH"));
		dto.add(linkTo(methodOn(PersonController.class).exportPage(0, 12, "asc", null)).withRel("exportPage").withType("GET").withTitle("Export people"));
		
	}
}
