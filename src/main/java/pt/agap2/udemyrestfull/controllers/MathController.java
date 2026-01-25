package pt.agap2.udemyrestfull.controllers;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.agap2.udemyrestfull.exception.UnsupportedMathOperationException;

@RestController
@RequestMapping("math")
public class MathController {

	@RequestMapping("sum/{numberOne}/{numberTwo}")
	public Double sum(@PathVariable("numberOne") String numberOne,
			@PathVariable("numberTwo") String numberTwo) throws Exception {
		
		if (! isNumeric(numberOne) || ! isNumeric(numberOne))
			throw new UnsupportedMathOperationException("Numero inválido");
		return convertNumber(numberOne) + convertNumber(numberTwo);
	}

	private Double convertNumber(String strNumber) {
		if (strNumber == null || strNumber.isEmpty())
			throw new UnsupportedMathOperationException("Numero inválido");;
		String number = strNumber.replace(",", ".");
		return Double.parseDouble(number);
	}

	private boolean isNumeric(String strNumber) {
		if (strNumber == null || strNumber.isEmpty())
			return false;
		String number = strNumber.replace(",", ".");
		return number.matches("[-+]?[0-9]*\\.?[0-9]+");
	}
}
