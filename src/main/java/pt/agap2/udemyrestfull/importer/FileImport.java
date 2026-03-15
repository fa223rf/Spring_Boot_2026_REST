package pt.agap2.udemyrestfull.importer;

import java.io.InputStream;
import java.util.List;

import pt.agap2.udemyrestfull.dto.PersonDTO;

public interface FileImport {
	List<PersonDTO> importFile(InputStream inputStream) throws Exception;
}
