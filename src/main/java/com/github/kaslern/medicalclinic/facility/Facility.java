package com.github.kaslern.medicalclinic.facility;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "facilities")
@ToString(exclude = {"doctors"})
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @Setter
    private String name;
    @Column(nullable = false)
    @Setter
    private String city;
    @Column(nullable = false)
    @Setter
    private String street;
    @Column(nullable = false)
    @Setter
    private String buildingNumber;
    @Column(nullable = false)
    @Setter
    private String zipCode;

    @ManyToMany
    @JoinTable(
            name = "doctor_facilities",
            joinColumns = @JoinColumn(name = "facility_id"),
            inverseJoinColumns = @JoinColumn(name = "doctor_id")
    )
    private Set<Doctor> doctors = new HashSet<>();

    public Facility(String zipCode, String buildingNumber, String street, String city, String name) {
        this.zipCode = zipCode;
        this.buildingNumber = buildingNumber;
        this.street = street;
        this.city = city;
        this.name = name;
    }

    public void addDoctor(Doctor doctor) {
    doctors.add(doctor);
    doctor.getFacilities().add(this);
    }

    public void removeDoctor(Doctor doctor) {
    doctors.remove(doctor);
    doctor.getFacilities().remove(this);
    }
}
