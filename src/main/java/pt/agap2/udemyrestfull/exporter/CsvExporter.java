package pt.agap2.udemyrestfull.exporter;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import pt.agap2.udemyrestfull.dto.PersonDTO;

@Component
public class CsvExporter implements FileExporter {

	@Override
	public Resource exportFile(List<PersonDTO> people) throws Exception {
		ByteArrayOutputStream os = new ByteArrayOutputStream();
		OutputStreamWriter osw = new OutputStreamWriter(os, StandardCharsets.UTF_8);
		CSVFormat format = CSVFormat.Builder.create().setHeader("ID", "First name", "Last name", "Address", "Gender", "Enabled").setSkipHeaderRecord(false).build();
		
		try (CSVPrinter printer = new CSVPrinter(osw, format)) {
			for (PersonDTO person : people) {
				printer.printRecord(
						person.getId(),
						person.getFirstName(),
						person.getLastName(),
						person.getAddress(),
						person.getGender(),
						person.getEnabled() == Boolean.TRUE ? "Yes" : "No"
						);
			}
		}
		return new ByteArrayResource(os.toByteArray());
	}

}
