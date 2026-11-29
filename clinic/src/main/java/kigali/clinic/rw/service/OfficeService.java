package kigali.clinic.rw.service;

import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OfficeService {


    private final OfficeRepository officeRepository;
    private final AppointmentRepository appointmentRepository;

    public OfficeService(OfficeRepository officeRepository, AppointmentRepository appointmentRepository) {
        this.officeRepository = officeRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public List<Office> getAllOffices() {
        return officeRepository.findAll();
    }

    public Optional<Office> getOfficeById(UUID id) {
        return officeRepository.findById(id);
    }

    public Optional<Object[]> getBusiestOffice() {
        List<Object[]> results = appointmentRepository.findBusiestOffice(PageRequest.of(0, 1));
        return results.stream().findFirst();
    }

    public Office createOffice(Office office) {
        return officeRepository.save(office);
    }

    public Office updateOffice(UUID id, Office officeDetails) {
        Office office = officeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Office not found with id: " + id));

        office.setName(officeDetails.getName());
        office.setOfficeNumber(officeDetails.getOfficeNumber());
        office.setDoctor(officeDetails.getDoctor());

        return officeRepository.save(office);
    }

    public void deleteOffice(UUID id) {
        officeRepository.deleteById(id);
    }

     @Transactional
     
    public void deleteByOfficeNumber(String officeNumber) {
        officeRepository.deleteByOfficeNumber(officeNumber);
}
}