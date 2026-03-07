package pt.agap2.udemyrestfull.integration.wrappers;

import java.util.List;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import pt.agap2.udemyrestfull.integration.PersonDTO;

@XmlRootElement
public class PagedPersonModel {

	@XmlElement(name = "content")
	private List<PersonDTO> content;

	public List<PersonDTO> getContent() {
		return content;
	}

	public void setContent(List<PersonDTO> content) {
		this.content = content;
	}
}
