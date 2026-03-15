package pt.agap2.udemyrestfull.importer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import pt.agap2.udemyrestfull.exception.BadRequestException;

@Component
public class FileImportFactory {

	@Autowired
	private ApplicationContext context;
	
	public FileImport getImporter(String fileName) {
		if (fileName.endsWith(".xlsx")) {
			return context.getBean(XlsxImporter.class); //new XlsxImporter();
		} else if (fileName.endsWith(".csv")) {
			return context.getBean(CsvImporter.class); //new CsvImporter();
		} else
			throw new BadRequestException("Formato do ficheiro não permitido.");
	}
}
