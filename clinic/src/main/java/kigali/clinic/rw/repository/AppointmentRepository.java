package kigali.clinic.rw.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    long countByPatient_Id(UUID patientId);

    long countByStatus(AppointmentStatus status);

    long countByAppointmentDate(LocalDate date);

    List<Appointment> findByStatusOrderByAppointmentDateAsc(AppointmentStatus status);

    List<Appointment> findByAppointmentDateBetweenOrderByAppointmentDateAsc(LocalDate start, LocalDate end);

    @Query("SELECT a FROM Appointment a WHERE a.appointmentDate BETWEEN :start AND :end")
    List<Appointment> findBetweenDates(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT a.status, COUNT(a) FROM Appointment a GROUP BY a.status")
    List<Object[]> countByStatus();

    default List<Object[]> countAppointmentsByStatus() {
        return countByStatus();
    }

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status <> :status ORDER BY a.appointmentDate ASC")
    List<Appointment> findByDoctorIdAndAppointmentDateAndStatusNotOrderByAppointmentDateAsc(
            @Param("doctorId") UUID doctorId,
            @Param("date") LocalDate date,
            @Param("status") AppointmentStatus status);

    boolean existsByDoctorIdAndAppointmentDateAndStatusNot(UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

    boolean existsByDoctor_IdAndAppointmentDateAndStatusNot(UUID doctorId, LocalDate appointmentDate, AppointmentStatus status);

    @Modifying
    @Query("UPDATE Appointment a SET a.status = :newStatus WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date")
    int cancelDoctorAppointmentsOnDate(@Param("doctorId") UUID doctorId,
                                      @Param("date") LocalDate date,
                                      @Param("newStatus") AppointmentStatus newStatus);

    @Modifying
    @Query("DELETE FROM Appointment a WHERE a.status = :status AND a.appointmentDate < :date")
    int deleteCancelledBefore(@Param("status") AppointmentStatus status, @Param("date") LocalDate date);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status <> :status")
    List<Appointment> findByDoctorIdDateAndStatusNot(@Param("doctorId") UUID doctorId,
                                                    @Param("date") LocalDate date,
                                                    @Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.patient.ssNumber = :ssNumber AND a.appointmentDate >= :date AND a.status IN :statuses ORDER BY a.appointmentDate ASC")
    List<Appointment> findByPatientSsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
            @Param("ssNumber") String ssNumber,
            @Param("date") LocalDate date,
            @Param("statuses") List<AppointmentStatus> statuses);

    @Query("SELECT d.firstName, d.lastName, COUNT(a) FROM Doctor d LEFT JOIN Appointment a ON a.doctor = d AND a.status = :status AND a.appointmentDate BETWEEN :start AND :end GROUP BY d.id, d.firstName, d.lastName HAVING COUNT(a) > 0 ORDER BY COUNT(a) DESC")
    List<Object[]> findDoctorWorkload(@Param("start") LocalDate start,
                                     @Param("end") LocalDate end,
                                     @Param("status") AppointmentStatus status);

    @Query("SELECT a FROM Appointment a WHERE a.doctor.id = :doctorId AND a.appointmentDate = :date AND a.status <> 'CANCELLED' ORDER BY a.appointmentDate ASC")
    List<Appointment> findByDoctorIdAndDateAndStatusNotCancelled(@Param("doctorId") UUID doctorId,
                                                                @Param("date") LocalDate date);

    @Query("SELECT d.office.id, COUNT(a) FROM Appointment a JOIN a.doctor d GROUP BY d.office.id ORDER BY COUNT(a) DESC")
    List<Object[]> findBusiestOffice(Pageable pageable);

    @Query("SELECT o.doctor.id, COUNT(o) FROM Appointment o WHERE o.status = :status AND o.appointmentDate >= :start AND o.appointmentDate <= :end GROUP BY o.doctor.id ORDER BY COUNT(o) DESC")
    List<Object[]> findBusiestOfficeByStatus(@Param("start") LocalDate start,
                                            @Param("end") LocalDate end,
                                            @Param("status") AppointmentStatus status,
                                            Pageable pageable);

    @Query("SELECT o.doctor.id, COUNT(o) FROM Appointment o WHERE o.status = :status GROUP BY o.doctor.id ORDER BY COUNT(o) DESC")
    List<Object[]> findBusiestOfficeByStatus(@Param("status") AppointmentStatus status, Pageable pageable);

    @Query("SELECT a FROM Appointment a WHERE a.id = :id")
    Appointment findOneById(@Param("id") UUID id);
}