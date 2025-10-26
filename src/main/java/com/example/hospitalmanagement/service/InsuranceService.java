package com.example.hospitalmanagement.service;

import com.example.hospitalmanagement.entity.Insurance;
import com.example.hospitalmanagement.entity.Patient;
import com.example.hospitalmanagement.repository.InsuranceRepository;
import com.example.hospitalmanagement.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InsuranceService {

    // Repositories must be final for @RequiredArgsConstructor to inject them
    private final InsuranceRepository insuranceRepository;
    private final PatientRepository patientRepository;

    // ✅ Assign insurance to a patient
    @Transactional
    public Patient assignInsuranceToPatient(Insurance insurance, Long patientId) {
        // Fetch patient from DB
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + patientId));

        // Maintain bidirectional relationship
        patient.setInsurance(insurance);
        insurance.setPatient(patient);

        // Save insurance to DB
        insuranceRepository.save(insurance);

        return patient;
    }

    // ✅ Disassociate insurance from a patient
    @Transactional
    public Patient disassociateInsuranceFromPatient(Long patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + patientId));

        Insurance insurance = patient.getInsurance();
        if (insurance != null) {
            // Break bidirectional link
            insurance.setPatient(null);
            patient.setInsurance(null);

            // Delete insurance if orphanRemoval is not used
            insuranceRepository.delete(insurance);
        }

        return patient;
    }

    // ✅ Get insurance by ID
    public Insurance getInsuranceById(Long insuranceId) {
        return insuranceRepository.findById(insuranceId)
                .orElseThrow(() -> new EntityNotFoundException("Insurance not found with id: " + insuranceId));
    }

    // ✅ List all insurances
    public List<Insurance> getAllInsurances() {
        return insuranceRepository.findAll();
    }

    // ✅ Create a new insurance
    public Insurance createInsurance(Insurance insurance) {
        return insuranceRepository.save(insurance);
    }

    // ✅ Delete insurance by ID
    @Transactional
    public void deleteInsurance(Long insuranceId) {
        Insurance insurance = insuranceRepository.findById(insuranceId)
                .orElseThrow(() -> new EntityNotFoundException("Insurance not found with id: " + insuranceId));

        // Break bidirectional link if exists
        Patient patient = insurance.getPatient();
        if (patient != null) {
            patient.setInsurance(null);
        }

        insuranceRepository.delete(insurance);
    }
}
