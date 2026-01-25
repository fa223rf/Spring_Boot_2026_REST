package pt.agap2.udemyrestfull.controllers;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import pt.agap2.udemyrestfull.exception.UnsupportedMathOperationException;

@RestController
@RequestMapping("math")
public class MathController {

	@RequestMapping("sum/{numberOne}/{numberTwo}")
	public Double sum(@PathVariable("numberOne") String numberOne,
			@PathVariable("numberTwo") String numberTwo) {
		
		if (! isNumeric(numberOne) || ! isNumeric(numberTwo))
			throw new UnsupportedMathOperationException("Numero inválido");
		return convertNumber(numberOne) + convertNumber(numberTwo);
	}
	
	@RequestMapping(value = "subtration/{numberOne}/{numberTwo}", method = RequestMethod.GET)
	public Double subtration(@PathVariable("numberOne") String numberOne,
			@PathVariable("numberTwo") String numberTwo) {
		
		if (! isNumeric(numberOne) || ! isNumeric(numberTwo))
			throw new UnsupportedMathOperationException("Numero inválido");
		return convertNumber(numberOne) - convertNumber(numberTwo);
	}
	
	@RequestMapping(value = "div/{numberOne}/{numberTwo}", method = RequestMethod.GET)
	public Double div(@PathVariable("numberOne") String numberOne,
			@PathVariable("numberTwo") String numberTwo) {
		
		if (! isNumeric(numberOne) || ! isNumeric(numberTwo))
			throw new UnsupportedMathOperationException("Numero inválido");
		return convertNumber(numberOne) / convertNumber(numberTwo);
	}
	
	@RequestMapping(value = "multiplica/{numberOne}/{numberTwo}", method = RequestMethod.GET)
	public Double multiplica(@PathVariable("numberOne") String numberOne,
			@PathVariable("numberTwo") String numberTwo) {
		
		if (! isNumeric(numberOne) || ! isNumeric(numberTwo))
			throw new UnsupportedMathOperationException("Numero inválido");
		return convertNumber(numberOne) * convertNumber(numberTwo);
	}
	
	@RequestMapping(value = "sqrt/{numberOne}", method = RequestMethod.GET)
	public Double raiz(@PathVariable("numberOne") String numberOne) {
		
		if (! isNumeric(numberOne))
			throw new UnsupportedMathOperationException("Numero inválido");
		return Math.sqrt(convertNumber(numberOne));
	}
	
	private Double convertNumber(String strNumber) {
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
