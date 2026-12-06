package pt.agap2.udemyrestfull.dto;

import org.springframework.hateoas.RepresentationModel;
import org.springframework.hateoas.server.core.Relation;

import pt.agap2.udemyrestfull.model.Gender;

@Relation(collectionRelation = "people")
public class PersonDTO extends RepresentationModel<PersonDTO> {

	private Long id;
	private String firstName;
	private String lastName;
	private String address;
	private Gender gender;
	private Boolean enabled;

	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public Gender getGender() {
		return gender;
	}
	public void setGender(Gender gender) {
		this.gender = gender;
	}
	public Boolean getEnabled() {
		return enabled;
	}
	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}
	
	public String getName() {
		return firstName + " " + lastName;
	}
	
	public String getGenero() {
		return gender.name();
	}
}
