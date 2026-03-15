package pt.agap2.udemyrestfull.exception;

public class BadRequestException extends RuntimeException {

	public BadRequestException(String message) {
		super (message);
	}
}
