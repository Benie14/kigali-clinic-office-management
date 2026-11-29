package kigali.clinic.rw.controller;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.service.OfficeService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/offices")
@CrossOrigin ("*")
public class OfficeController {

    private final OfficeService officeService;

    public OfficeController(OfficeService officeService) {
        this.officeService = officeService;
    }



    @GetMapping
    public List<Office> getAll() {
        return officeService.getAllOffices();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Office> getById(@PathVariable UUID id) {
        return officeService.getOfficeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/busiest")
    public ResponseEntity<?> getBusiestOffice() {
        return officeService.getBusiestOffice()
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.ok("No appointments yet"));
    }

    @PostMapping(value="/save")
    public ResponseEntity<Office> create(@RequestBody Office office) {
        return ResponseEntity.ok(officeService.createOffice(office));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Office> update(@PathVariable UUID id, @RequestBody Office office) {
        return ResponseEntity.ok(officeService.updateOffice(id, office));
    }

    @DeleteMapping("/{officeNumber}")
    public ResponseEntity<Void> deleteByOfficeNumber(@PathVariable String officeNumber) {
        officeService.deleteByOfficeNumber(officeNumber);
        return ResponseEntity.ok().build();
    }
}