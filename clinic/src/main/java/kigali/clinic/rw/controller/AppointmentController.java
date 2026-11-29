package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.PrescriptionRepository;
import kigali.clinic.rw.service.AppointmentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PrescriptionRepository prescriptionRepository;

    public AppointmentController(AppointmentService appointmentService,
                                AppointmentRepository appointmentRepository,
                                PrescriptionRepository prescriptionRepository) {
        this.appointmentService = appointmentService;
        this.prescriptionRepository = prescriptionRepository;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody Appointment appointment) {
        if (appointment.getAppointmentDate() != null && appointment.getAppointmentDate().isBefore(LocalDate.now())) {
            return ResponseEntity.status(400).body("Appointment date cannot be in the past");
        }

        if (appointment.getDoctor() == null || appointment.getPatient() == null || appointment.getAppointmentDate() == null) {
            return ResponseEntity.status(400).body("Doctor, patient, and appointment date must be provided");
        }

        Optional<Appointment> saved = appointmentService.saveAppointment(appointment);
        if (saved.isPresent()) {
            return ResponseEntity.ok(saved.get());
        } else {
            return ResponseEntity.status(409).body("Doctor is already booked on that date");
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable UUID id, @RequestParam AppointmentStatus status) {
        String result = appointmentService.updateStatus(id, status).orElse("NOT_FOUND");

        if (result.equals("NOT_FOUND")) {
            return ResponseEntity.status(404).body("The appointment with that id does not exist");
        }
        if (result.startsWith("INVALID:")) {
            String[] parts = result.split(":");
            return ResponseEntity.status(400).body("Cannot change status from " + parts[1] + " to " + parts[2]);
        }

        return ResponseEntity.ok("Appointment status updated successfully");
    }

    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<String> reschedule(@PathVariable UUID id, @RequestParam String newDate) {
        LocalDate date = LocalDate.parse(newDate);
        String result = appointmentService.rescheduleAppointment(id, date).orElse("NOT_FOUND");

        if (result.equals("NOT_FOUND")) {
            return ResponseEntity.status(404).body("The appointment with that id does not exist");
        }
        if (result.equals("FINAL_STATUS")) {
            Appointment appointment = appointmentService.getAppointmentById(id).orElse(null);
            if (appointment != null && appointment.getStatus() == AppointmentStatus.COMPLETED) {
                return ResponseEntity.status(400).body("A COMPLETED appointment cannot be rescheduled");
            }
            return ResponseEntity.status(400).body("A CANCELLED appointment cannot be rescheduled");
        }
        if (result.equals("PAST_DATE")) {
            return ResponseEntity.status(400).body("Appointment date cannot be in the past");
        }
        if (result.equals("DOCTOR_BOOKED")) {
            return ResponseEntity.status(409).body("Doctor is already booked on that date");
        }

        return ResponseEntity.ok("Appointment rescheduled successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        if (prescriptionRepository.existsByAppointmentId(id)) {
            return ResponseEntity.status(409).body("That appointment has prescriptions, delete them first");
        }

        if (appointmentService.getAppointmentById(id).isPresent()) {
            appointmentService.deleteAppointment(id);
        }

        return ResponseEntity.ok("Appointment deleted successfully");
    }

    @GetMapping("/by-status")
    public List<Appointment> byStatus(@RequestParam AppointmentStatus status) {
        return appointmentService.findByStatus(status);
    }

    @GetMapping("/between")
    public List<Appointment> between(@RequestParam String start, @RequestParam String end) {
        return appointmentService.findBetween(LocalDate.parse(start), LocalDate.parse(end));
    }

    @GetMapping("/stats/by-status")
    public List<Object[]> countByStatus() {
        return appointmentService.countByStatus();
    }

    @GetMapping("/page")
    public Page<Appointment> page(@RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "5") int size,
                                  @RequestParam(defaultValue = "appointmentDate,desc") String sort) {
        String[] sortParts = sort.split(",");
        Sort.Direction direction = sortParts.length > 1
                ? Sort.Direction.fromString(sortParts[1])
                : Sort.Direction.ASC;
        return appointmentService.getPage(PageRequest.of(page, size, Sort.by(direction, sortParts[0])));
    }

    @PatchMapping("/cancel-day")
    public String cancelDay(@RequestParam UUID doctorId, @RequestParam String date) {
        int cancelled = appointmentService.cancelDoctorAppointmentsOnDate(doctorId, LocalDate.parse(date));
        return cancelled + " appointments cancelled";
    }

    @DeleteMapping("/cancelled-before")
    public String deleteCancelledBefore(@RequestParam String date) {
        int deleted = appointmentService.deleteCancelledBefore(LocalDate.parse(date));
        return deleted + " appointments deleted";
    }
}
