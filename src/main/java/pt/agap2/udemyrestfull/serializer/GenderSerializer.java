package pt.agap2.udemyrestfull.serializer;

import java.io.IOException;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import pt.agap2.udemyrestfull.model.Gender;

public final class GenderSerializer extends JsonSerializer<Gender> {

	@Override
	public void serialize(Gender gender, JsonGenerator gen, SerializerProvider serializers) throws IOException {
		String formatedGender = Gender.Male == gender ? "M" : "F";
		gen.writeString(formatedGender);
	}

}
