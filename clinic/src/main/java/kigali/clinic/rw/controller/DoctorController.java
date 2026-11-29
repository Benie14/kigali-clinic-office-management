package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.AppointmentService;
import kigali.clinic.rw.service.DoctorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;

    public DoctorController(DoctorService doctorService, AppointmentService appointmentService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
    }

    @PutMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> addSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String result = doctorService.addSpecializationToDoctor(doctorId, specializationId);
        
        if (result.equals("DOCTOR_NOT_FOUND")) {
            return ResponseEntity.status(404).body("The doctor with that id does not exist");
        }
        if (result.equals("SPEC_NOT_FOUND")) {
            return ResponseEntity.status(404).body("That specialization does not exist");
        }
        if (result.equals("ALREADY_HAS_SPECIALIZATION")) {
            return ResponseEntity.status(409).body("The doctor already has that specialization");
        }
        
        return ResponseEntity.ok("Specialization added to the doctor");
    }

    @DeleteMapping("/{doctorId}/specializations/{specializationId}")
    public ResponseEntity<String> removeSpecialization(@PathVariable UUID doctorId, @PathVariable UUID specializationId) {
        String result = doctorService.removeSpecializationFromDoctor(doctorId, specializationId);
        
        if (result.equals("DOCTOR_NOT_FOUND")) {
            return ResponseEntity.status(404).body("The doctor with that id does not exist");
        }
        if (result.equals("SPEC_NOT_FOUND")) {
            return ResponseEntity.status(404).body("That specialization does not exist");
        }
        if (result.equals("DOES_NOT_HAVE_SPECIALIZATION")) {
            return ResponseEntity.status(409).body("The doctor does not have that specialization");
        }
        
        return ResponseEntity.ok("Specialization removed from the doctor");
    }

    @GetMapping("/offices/free")
    public List<Office> getFreeOffices() {
        return doctorService.getFreeOffices();
    }

    @PatchMapping("/{doctorId}/office")
    public ResponseEntity<String> moveOffice(@PathVariable UUID doctorId, @RequestParam int officeNumber) {
        String msg = doctorService.moveDoctorOffice(doctorId, officeNumber);
        
        if (msg.equals("DOCTOR_NOT_FOUND")) {
            return ResponseEntity.status(404).body("The doctor with that id does not exist");
        }
        if (msg.equals("OFFICE_NOT_FOUND")) {
            return ResponseEntity.status(404).body("The office with that office number does not exist");
        }
        if (msg.equals("OFFICE_TAKEN")) {
            return ResponseEntity.status(409).body("That office is taken by other doctor");
        }
        
        return ResponseEntity.ok("Office changed successfully");
    }

    @GetMapping("/{doctorId}/agenda")
    public ResponseEntity<?> getAgenda(@PathVariable UUID doctorId, @RequestParam String date) {
        if (doctorService.getDoctorById(doctorId).isEmpty()) {
            return ResponseEntity.status(404).body("The doctor with that id does not exist");
        }
        LocalDate parsedDate = LocalDate.parse(date);
        return ResponseEntity.ok(appointmentService.findAgenda(doctorId, parsedDate));
    }

    @GetMapping("/search")
    public List<?> search(@RequestParam String name) {
        return doctorService.searchDoctorsByName(name);
    }
}