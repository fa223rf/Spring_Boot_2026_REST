package pt.agap2.udemyrestfull.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import pt.agap2.udemyrestfull.config.FileStorageConfig;
import pt.agap2.udemyrestfull.exception.FileStorageException;

@Service
public class FileStorageService {

	private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
	private final Path fileStorageLocation;

	@Autowired
	public FileStorageService(FileStorageConfig fileStConfig) {
		fileStorageLocation = Paths.get(fileStConfig.getUploadDir()).toAbsolutePath().normalize();
		try {
			Files.createDirectories(fileStorageLocation);
		} catch (IOException e) {
			logger.error("Não pode criar o diretório onde os ficheiros são guardados.");
			throw new FileStorageException("Não pode criar o diretório onde os ficheiros são guardados", e);
		}
	}

	public String storeFile(MultipartFile file) {
		String fileName = StringUtils.cleanPath(file.getOriginalFilename());
		if (fileName.contains("..")) {
			logger.error("Filename cointains a invalid path sequence {}", fileName);
			throw new FileStorageException("Sorry! Filename cointains a invalid path sequence " + fileName);
		}
		Path targetLocation = fileStorageLocation.resolve(fileName);
		logger.info("A gravar ficheiro em disco");
		try {
			Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
			return fileName;
		} catch (IOException e) {
			logger.error("O ficheiro {} não pode ser guardado.", fileName);
			throw new FileStorageException("O ficheiro " + fileName + " não pode ser guardado.", e);
		}
	}
	
}
