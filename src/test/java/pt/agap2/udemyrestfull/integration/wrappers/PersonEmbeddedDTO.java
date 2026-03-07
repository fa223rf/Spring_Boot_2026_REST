package pt.agap2.udemyrestfull.integration.wrappers;

import java.util.List;

import pt.agap2.udemyrestfull.integration.PersonDTO;

public class PersonEmbeddedDTO {

	private List<PersonDTO> people;

	public List<PersonDTO> getPeople() {
		return people;
	}

	public void setPeople(List<PersonDTO> people) {
		this.people = people;
	}
	
	
}
