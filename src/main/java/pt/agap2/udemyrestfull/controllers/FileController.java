package pt.agap2.udemyrestfull.controllers;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import jakarta.servlet.http.HttpServletRequest;
import pt.agap2.udemyrestfull.dto.UploadFileResponseDTO;
import pt.agap2.udemyrestfull.service.FileStorageService;

@RestController
@RequestMapping("file/v1")
public class FileController implements FileControllerDocs {
	private final Logger logger = LoggerFactory.getLogger(FileController.class);
	@Autowired
	private FileStorageService service;
	
	@PostMapping("uploadFile")
	@Override
	public UploadFileResponseDTO uploadFile(@RequestParam("file") MultipartFile file) {
		var fileName = service.storeFile(file);
		var fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath().path("/file/v1/downloadFile/").path(fileName).toUriString();
		return new UploadFileResponseDTO(fileName, fileDownloadUri, file.getContentType(), file.getSize());
	}

	@PostMapping("uploadMultipleFiles")
	@Override
	public List<UploadFileResponseDTO> uploadFile(@RequestParam("files") MultipartFile[] files) {
		return Arrays.asList(files).stream().map(file -> uploadFile(file)).collect(Collectors.toList());
	}

	@GetMapping("downloadFile/{fileName:.+}")
	@Override
	public ResponseEntity<Resource> downloadFile(@PathVariable String fileName, HttpServletRequest request) {
		String contentType = null;
		Resource resource = service.loadFileAsResouce(fileName);
		try {
			contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
		} catch (IOException e) {
			logger.error("Erro ao determinar o Mime Type do ficheiro.");
		}
		if (contentType == null)
			contentType = "application/octet-stream";
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType(contentType))
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
				.body(resource);
	}
}
