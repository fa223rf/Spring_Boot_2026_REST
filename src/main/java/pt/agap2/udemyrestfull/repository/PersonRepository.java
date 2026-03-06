package pt.agap2.udemyrestfull.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import pt.agap2.udemyrestfull.model.Person;

public interface PersonRepository extends JpaRepository<Person, Long> {

	@Modifying(clearAutomatically = true)
	@Query("update Person p set p.enabled=false where p.id=:id")
	void disablePerson(@Param("id") Long id);
	
	@Query("SELECT p FROM Person p WHERE p.firstName LIKE LOWER(CONCAT('%',:firstName,'%'))")
	Page<Person> findPeopleByName(@Param("firstName") String firstName, Pageable pageable);
}
