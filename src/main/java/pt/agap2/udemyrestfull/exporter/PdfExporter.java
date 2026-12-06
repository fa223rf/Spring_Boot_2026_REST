package pt.agap2.udemyrestfull.exporter;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import pt.agap2.udemyrestfull.dto.PersonDTO;

@Component
public class PdfExporter implements FileExporter {

	@Override
	public Resource exportFile(List<PersonDTO> people) throws Exception {
		InputStream inputStream = getClass().getResourceAsStream("/templates/people.jrxml");
		if (inputStream == null)
			throw new RuntimeException("Template file not found: /templates/people.jrxml");
		JasperReport jasperReport = JasperCompileManager.compileReport(inputStream);
		JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(people);
		Map<String, Object> params = new HashMap<>();
//		params.put("title", "People Report");
		JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, params, dataSource);
		try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
			JasperExportManager.exportReportToPdfStream(jasperPrint, os);
			return new ByteArrayResource(os.toByteArray());
		}
	}

}
