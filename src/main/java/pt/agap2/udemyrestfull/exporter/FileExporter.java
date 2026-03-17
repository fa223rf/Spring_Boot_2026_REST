package pt.agap2.udemyrestfull.exporter;

import java.util.List;

import org.springframework.core.io.Resource;

import pt.agap2.udemyrestfull.dto.PersonDTO;

public interface FileExporter {
	Resource exportFile(List<PersonDTO> people) throws Exception;
}
