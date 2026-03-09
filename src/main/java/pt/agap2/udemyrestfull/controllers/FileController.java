package pt.agap2.udemyrestfull.controllers;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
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

	@Override
	public ResponseEntity<?> downloadFile(String fileName, HttpServletRequest request) {
		// TODO Auto-generated method stub
		return null;
	}

}
