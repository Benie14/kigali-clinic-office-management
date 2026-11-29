package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Optional<Appointment> saveAppointment(Appointment appointment) {
        if (appointment == null || appointment.getDoctor() == null || appointment.getPatient() == null || appointment.getAppointmentDate() == null) {
            return Optional.empty();
        }

        if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return Optional.empty();
        }

        appointment.setStatus(AppointmentStatus.SCHEDULED);

        boolean booked = appointmentRepository.existsByDoctor_IdAndAppointmentDateAndStatusNot(
                appointment.getDoctor().getId(), appointment.getAppointmentDate(), AppointmentStatus.CANCELLED);
        if (booked) {
            return Optional.empty();
        }

        return Optional.of(appointmentRepository.save(appointment));
    }

    public List<Appointment> findByStatus(AppointmentStatus status) {
        return appointmentRepository.findByStatusOrderByAppointmentDateAsc(status);
    }

    public List<Appointment> findBetween(LocalDate start, LocalDate end) {
        return appointmentRepository.findByAppointmentDateBetweenOrderByAppointmentDateAsc(start, end);
    }

    public List<Object[]> countByStatus() {
        return appointmentRepository.countAppointmentsByStatus();
    }

    public Page<Appointment> getPage(Pageable pageable) {
        return appointmentRepository.findAll(pageable);
    }

    @Transactional
    public int cancelDoctorAppointmentsOnDate(UUID doctorId, LocalDate date) {
        return appointmentRepository.cancelDoctorAppointmentsOnDate(doctorId, date, AppointmentStatus.CANCELLED);
    }

    @Transactional
    public int deleteCancelledBefore(LocalDate date) {
        return appointmentRepository.deleteCancelledBefore(AppointmentStatus.CANCELLED, date);
    }

    public Optional<Appointment> getAppointmentById(UUID id) {
        return appointmentRepository.findById(id);
    }

    public void deleteAppointment(UUID id) {
        appointmentRepository.deleteById(id);
    }

    public Optional<String> updateStatus(UUID id, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) {
            return Optional.of("NOT_FOUND");
        }

        AppointmentStatus current = appointment.getStatus();
        boolean valid = isValidTransition(current, newStatus);
        if (!valid) {
            return Optional.of("INVALID:" + current + ":" + newStatus);
        }

        appointment.setStatus(newStatus);
        appointmentRepository.save(appointment);
        return Optional.of("UPDATED");
    }

    public Optional<String> rescheduleAppointment(UUID id, LocalDate newDate) {
        Appointment appointment = appointmentRepository.findById(id).orElse(null);
        if (appointment == null) {
            return Optional.of("NOT_FOUND");
        }

        if (appointment.getStatus() == AppointmentStatus.COMPLETED || appointment.getStatus() == AppointmentStatus.CANCELLED) {
            return Optional.of("FINAL_STATUS");
        }
        if (newDate.isBefore(LocalDate.now())) {
            return Optional.of("PAST_DATE");
        }

        boolean booked = appointmentRepository.existsByDoctorIdAndAppointmentDateAndStatusNot(
                appointment.getDoctor().getId(), newDate, AppointmentStatus.CANCELLED);
        if (booked) {
            return Optional.of("DOCTOR_BOOKED");
        }

        appointment.setAppointmentDate(newDate);
        appointment.setStatus(AppointmentStatus.SCHEDULED);
        appointmentRepository.save(appointment);
        return Optional.of("UPDATED");
    }

    public List<Appointment> findAgenda(UUID doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndDateAndStatusNotCancelled(doctorId, date);
    }

    public List<Appointment> findUpcomingByPatient(String ssNumber) {
        return appointmentRepository.findByPatientSsNumberAndAppointmentDateGreaterThanEqualAndStatusInOrderByAppointmentDateAsc(
                ssNumber, LocalDate.now(), Arrays.asList(AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED));
    }

    private boolean isValidTransition(AppointmentStatus current, AppointmentStatus next) {
        if (current == null || next == null) {
            return false;
        }
        if (current == AppointmentStatus.COMPLETED || current == AppointmentStatus.CANCELLED) {
            return false;
        }
        if (current == AppointmentStatus.SCHEDULED) {
            return next == AppointmentStatus.CONFIRMED || next == AppointmentStatus.CANCELLED;
        }
        if (current == AppointmentStatus.CONFIRMED) {
            return next == AppointmentStatus.COMPLETED || next == AppointmentStatus.CANCELLED;
        }
        return false;
    }
}