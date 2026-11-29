package kigali.clinic.rw.repository;

import java.util.UUID;
import kigali.clinic.rw.domain.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PatientRepository extends JpaRepository<Patient, UUID> {

	List<Patient> findByLastNameIgnoreCaseOrderByFirstNameAsc(String lastName);

	boolean existsBySsNumber(String ssNumber);

	@Query("SELECT DISTINCT p FROM Appointment a JOIN a.patient p WHERE a.doctor.id = :doctorId")
	List<Patient> findPatientsOfDoctor(@Param("doctorId") UUID doctorId);

	@Query("SELECT p FROM Patient p JOIN p.appointments a GROUP BY p " +
			"HAVING COUNT(a) >= :minimum ORDER BY COUNT(a) DESC")
	List<Patient> findFrequentPatients(@Param("minimum") long minimum);
}