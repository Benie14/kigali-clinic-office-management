package kigali.clinic.rw.repository;

import java.util.List;
import java.util.UUID;

import kigali.clinic.rw.domain.Prescription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, UUID> {

    List<Prescription> findByAppointment_Id(UUID appointmentId);

    @Query("SELECT p FROM Prescription p JOIN p.appointment a JOIN a.patient pat WHERE pat.ssNumber = :ssNumber ORDER BY p.issuedDate DESC")
    List<Prescription> findByPatientSsNumberOrderByIssuedDateDesc(@Param("ssNumber") String ssNumber);

    @Query("SELECT p.medicineName, COUNT(p) FROM Prescription p GROUP BY p.medicineName ORDER BY COUNT(p) DESC")
    List<Object[]> countTopMedicines();

    boolean existsByAppointmentId(UUID appointmentId);
}
