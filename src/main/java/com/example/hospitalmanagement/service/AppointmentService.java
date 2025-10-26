package com.example.hospitalmanagement.service;

import com.example.hospitalmanagement.entity.Appointment;
import com.example.hospitalmanagement.entity.Doctor;
import com.example.hospitalmanagement.entity.Patient;
import com.example.hospitalmanagement.repository.AppointmentRepository;
import com.example.hospitalmanagement.repository.DoctorRepository;
import com.example.hospitalmanagement.repository.PatientRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    // ✅ Create a new appointment
    @Transactional
    public Appointment createAppointment(Appointment appointment, Long doctorId, Long patientId) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with id: " + doctorId));
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with id: " + patientId));

        if (appointment.getId() != null)
            throw new IllegalArgumentException("New appointment cannot have an ID");

        // Set relationships
        appointment.setDoctor(doctor);
        appointment.setPatient(patient);

        // Maintain bidirectional relationship
        doctor.getAppointments().add(appointment);
        patient.getAppointments().add(appointment);

        return appointmentRepository.save(appointment);
    }

    // ✅ Get appointment by ID
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found with id: " + id));
    }

    // ✅ Reassign appointment to another doctor
    @Transactional
    public Appointment reassignAppointmentToAnotherDoctor(Long appointmentId, Long newDoctorId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found with id: " + appointmentId));

        Doctor oldDoctor = appointment.getDoctor();
        Doctor newDoctor = doctorRepository.findById(newDoctorId)
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with id: " + newDoctorId));

        // Remove from old doctor's appointments
        oldDoctor.getAppointments().remove(appointment);

        // Assign new doctor
        appointment.setDoctor(newDoctor);
        newDoctor.getAppointments().add(appointment);

        return appointment;
    }

    // ✅ Delete appointment
    @Transactional
    public void deleteAppointment(Long appointmentId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new EntityNotFoundException("Appointment not found with id: " + appointmentId));

        // Maintain bidirectional consistency
        appointment.getDoctor().getAppointments().remove(appointment);
        appointment.getPatient().getAppointments().remove(appointment);

        appointmentRepository.delete(appointment);
    }

    // ✅ List all appointments
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
}
