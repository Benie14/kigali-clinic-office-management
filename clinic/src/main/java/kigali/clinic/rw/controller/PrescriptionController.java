package kigali.clinic.rw.controller;

import java.util.List;
import java.util.UUID;

import kigali.clinic.rw.domain.Prescription;
import kigali.clinic.rw.service.PrescriptionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(@RequestParam UUID appointmentId, @RequestBody Prescription prescription) {
        String result = prescriptionService.savePrescription(appointmentId, prescription);
        if ("NOT_FOUND".equals(result)) {
            return ResponseEntity.status(404).body("The appointment with that id does not exist");
        }
        if ("NOT_COMPLETED".equals(result)) {
            return ResponseEntity.status(400).body("Prescriptions are only for COMPLETED appointments");
        }
        return ResponseEntity.status(201).body("Prescription saved successfully");
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getByAppointment(@PathVariable UUID appointmentId) {
        List<Prescription> list = prescriptionService.getPrescriptionsForAppointment(appointmentId);
        if (list == null) {
            return ResponseEntity.status(404).body("The appointment with that id does not exist");
        }
        return ResponseEntity.ok(list);
    }

    @GetMapping("/patient/{ssNumber}")
    public List<Prescription> getByPatient(@PathVariable String ssNumber) {
        return prescriptionService.getPrescriptionsForPatient(ssNumber);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> update(@PathVariable UUID id, @RequestBody Prescription prescription) {
        String result = prescriptionService.updatePrescription(id, prescription);
        if (result.contains("does not exist")) {
            return ResponseEntity.status(404).body(result);
        }
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable UUID id) {
        String result = prescriptionService.deletePrescription(id);
        if (result.contains("does not exist")) {
            return ResponseEntity.status(404).body(result);
        }
        return ResponseEntity.ok(result);
    }
}