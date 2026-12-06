package pt.agap2.udemyrestfull.controllers;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import pt.agap2.udemyrestfull.dto.PersonDTO;
import pt.agap2.udemyrestfull.exporter.FileExporterFactory;
import pt.agap2.udemyrestfull.service.PersonService;

//@CrossOrigin(origins = "http://localhost:8080")
@RestController
@RequestMapping("person")
@Tag(name = "People", description = "Endereço para gestão de pessoas")
public class PersonController implements PersonControllerDocs {

	@Autowired
	private PersonService service;

	@Override
	@GetMapping(produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public ResponseEntity<PagedModel<EntityModel<PersonDTO>>> findAll(@RequestParam(value = "page", defaultValue = "0") Integer page,
			@RequestParam(value = "size", defaultValue = "12") Integer size,
			@RequestParam(value = "direction", defaultValue = "asc") String direction) {
		Direction direc = "desc".equalsIgnoreCase(direction) ? Direction.DESC : Direction.ASC;
		return ResponseEntity.ok(service.findAll(PageRequest.of(page, size, Sort.by(direc, "firstName"))));
	}
	
	@Override
	@GetMapping(value = "/findByName/{firstName}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public ResponseEntity<PagedModel<EntityModel<PersonDTO>>> findByName(@PathVariable("firstName") String firstName,
			@RequestParam(value = "page", defaultValue = "0") Integer page,
			@RequestParam(value = "size", defaultValue = "12") Integer size,
			@RequestParam(value = "direction", defaultValue = "asc") String direction) {
		Direction direc = "desc".equalsIgnoreCase(direction) ? Direction.DESC : Direction.ASC;
		return ResponseEntity.ok(service.findByName(firstName, PageRequest.of(page, size, Sort.by(direc, "firstName"))));
	}	

	@Override
	@GetMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public PersonDTO obterPessoa(@PathVariable("id") Long id) {
		return service.findById(id);
	}

	@Override
	@PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE},
			produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public PersonDTO create(@RequestBody PersonDTO p) {
		return service.create(p);
	}
	
	@Override
	@PutMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE},
			produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public PersonDTO update(@RequestBody PersonDTO p) {
		return service.update(p);
	}

	@Override
	@PatchMapping(value = "/{id}", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public PersonDTO disablePerson(@PathVariable("id") Long id) {
		return service.disablePerson(id);
	}

	@Override
	@DeleteMapping(value = "/{id}")
	public ResponseEntity<?> delete(@PathVariable("id") Long id) {
		service.delete(id);
		return ResponseEntity.noContent().build();
	}

	@Override
	@PostMapping(value = "massCreation", produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE, MediaType.APPLICATION_YAML_VALUE})
	public List<PersonDTO> massiveCreation(@RequestParam("file") MultipartFile file) {
		return service.massCreation(file);
	}

	@Override
	@GetMapping(value = "exportPage", produces = {FileExporterFactory.TEXT_CSV, FileExporterFactory.APPLICATION_XLSX, FileExporterFactory.APPLICATION_PDF})
	public ResponseEntity<Resource> exportPage(Integer page, Integer size, String direction, HttpServletRequest request) {
		Direction direc = "desc".equalsIgnoreCase(direction) ? Direction.DESC : Direction.ASC;
		Pageable pageReq = PageRequest.of(page, size, Sort.by(direc, "firstName"));
		String acceptHeader = request.getHeader(HttpHeaders.ACCEPT);
		Resource file = service.export(pageReq, acceptHeader);
		Map<String, String> extensionMap = Map.of(
				FileExporterFactory.TEXT_CSV, ".csv",
				FileExporterFactory.APPLICATION_XLSX, ".xlsx",
				FileExporterFactory.APPLICATION_PDF, ".pdf"
				);
		var fileExtension = extensionMap.getOrDefault(acceptHeader, "");
		if (acceptHeader == null)
			acceptHeader = "application/octet-stream";
		var fileName = "people_exported" + fileExtension;
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(acceptHeader))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
				.body(file);
	}
}
