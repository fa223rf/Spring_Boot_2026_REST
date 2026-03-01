package pt.agap2.udemyrestfull.integration;

import java.util.Map;
import java.util.stream.Stream;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.test.context.ContextConfiguration;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.lifecycle.Startables;

@ContextConfiguration(initializers = {AbstractIntegrationTest.Initializer.class})
public class AbstractIntegrationTest {

	static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

		MySQLContainer<?> mysql = new MySQLContainer<>("mysql:9.1.0");

		@Override
		public void initialize(ConfigurableApplicationContext applicationContext) {
			startContainers();
			ConfigurableEnvironment envoriment = applicationContext.getEnvironment();
			MapPropertySource testContainers = new MapPropertySource("testcontainers", createConnectionConfiguration());
			envoriment.getPropertySources().addFirst(testContainers);
		}

		private Map<String, Object> createConnectionConfiguration() {
			return Map.of(
					"spring.datasource.url", mysql.getJdbcUrl(),
					"spring.datasource.username", mysql.getUsername(),
					"spring.datasource.password", mysql.getPassword()
					);
		}

		private void startContainers() {
			Startables.deepStart(Stream.of(mysql)).join();
		}

	}

}
