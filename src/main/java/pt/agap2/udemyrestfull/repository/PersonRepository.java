package pt.agap2.udemyrestfull.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import pt.agap2.udemyrestfull.model.Person;

public interface PersonRepository extends JpaRepository<Person, Long> {

	@Query("select case when count(p) > 0 then true else false end from Person p where p.firstName=?1 and p.gender='Male'")
	boolean existsByFirstName(String name);

	@Query("select p from Person p where p.firstName in ?1")
	List<Person> getPersons(Collection<String> names);
}
