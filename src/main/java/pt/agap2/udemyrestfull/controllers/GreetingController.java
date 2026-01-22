package pt.agap2.udemyrestfull.controllers;

import java.util.concurrent.atomic.AtomicLong;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import pt.agap2.udemyrestfull.model.Greeting;

@RestController
public class GreetingController {

	private static final String TEMPLATE = "Hello, %s";
	private final AtomicLong counter = new AtomicLong();

	@RequestMapping("greeting")
	public Greeting greeting(@RequestParam(value = "name", defaultValue = "world") String name) {
		return new Greeting(counter.getAndIncrement(), String.format(TEMPLATE, name));
	}
}
