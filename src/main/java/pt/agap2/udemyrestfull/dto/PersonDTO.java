package pt.agap2.udemyrestfull.dto;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import pt.agap2.udemyrestfull.model.Gender;
import pt.agap2.udemyrestfull.serializer.GenderSerializer;

public class PersonDTO {

	private Long id;
	private String firstName;
	private String lastName;
	private String address;
	@JsonSerialize(using = GenderSerializer.class)
	private Gender gender;
	@JsonFormat(pattern = "dd-MM-yyyy")
	private LocalDate birthDay = LocalDate.now();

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
	public LocalDate getBirthDay() {
		return birthDay;
	}
	public void setBirthDay(LocalDate birthDay) {
		this.birthDay = birthDay;
	}
}
