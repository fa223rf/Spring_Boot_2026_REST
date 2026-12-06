package pt.agap2.udemyrestfull.exporter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import pt.agap2.udemyrestfull.exception.BadRequestException;

@Component
public class FileExporterFactory {

	public static final String TEXT_CSV = "text/csv";
	public static final String APPLICATION_XLSX = "application/xlsx";
	public static final String APPLICATION_PDF = "application/pdf";

	@Autowired
	private ApplicationContext context;
	
	public FileExporter getExporter(String acceptHeader) {
		if (TEXT_CSV.equalsIgnoreCase(acceptHeader))
			return context.getBean(CsvExporter.class);
		
		if (APPLICATION_XLSX.equalsIgnoreCase(acceptHeader))
			return context.getBean(XlsxExporter.class);

		if (APPLICATION_PDF.equalsIgnoreCase(acceptHeader))
			return context.getBean(PdfExporter.class);
		
		throw new BadRequestException("Accept Header não permitido.");
	}
}
