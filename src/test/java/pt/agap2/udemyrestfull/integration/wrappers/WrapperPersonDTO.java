package pt.agap2.udemyrestfull.integration.wrappers;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WrapperPersonDTO {

	@JsonProperty("_embedded")
	private PersonEmbeddedDTO embedded;

	public PersonEmbeddedDTO getEmbedded() {
		return embedded;
	}

	public void setEmbedded(PersonEmbeddedDTO embedded) {
		this.embedded = embedded;
	}
}
