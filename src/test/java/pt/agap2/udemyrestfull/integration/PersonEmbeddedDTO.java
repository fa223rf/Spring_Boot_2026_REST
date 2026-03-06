package pt.agap2.udemyrestfull.integration;

import java.util.List;

class PersonEmbeddedDTO {

	private List<PersonDTO> people;

	public List<PersonDTO> getPeople() {
		return people;
	}

	public void setPeople(List<PersonDTO> people) {
		this.people = people;
	}
	
	
}
