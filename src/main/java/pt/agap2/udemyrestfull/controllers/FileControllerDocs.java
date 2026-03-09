package pt.agap2.udemyrestfull.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import pt.agap2.udemyrestfull.dto.UploadFileResponseDTO;

@Tag(name = "Endpoint files")
public interface FileControllerDocs {
	UploadFileResponseDTO uploadFile(MultipartFile file);
	List<UploadFileResponseDTO> uploadFile(MultipartFile[] file);
	ResponseEntity<?> downloadFile(String fileName, HttpServletRequest request);
}
