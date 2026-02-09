package pt.agap2.udemyrestfull.dto;

import com.fasterxml.jackson.annotation.JsonFilter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import pt.agap2.udemyrestfull.model.Gender;
import pt.agap2.udemyrestfull.serializer.GenderSerializer;

@JsonFilter("PersonFilter")
public class PersonDTO {

	private Long id;
	private String firstName;
	@JsonInclude(value = JsonInclude.Include.NON_NULL)
	private String lastName;
	private String address;
	@JsonSerialize(using = GenderSerializer.class)
	private Gender gender;
	@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
	private String phoneNumber = "";
	private String sensitiveData = "Foo bar";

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
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getSensitiveData() {
		return sensitiveData;
	}
	public void setSensitiveData(String sensitiveData) {
		this.sensitiveData = sensitiveData;
	}
}
