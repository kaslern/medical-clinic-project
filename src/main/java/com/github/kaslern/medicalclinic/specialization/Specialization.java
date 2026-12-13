package com.github.kaslern.medicalclinic.specialization;

import com.github.kaslern.medicalclinic.doctor.Doctor;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "specializations")
@ToString(exclude = {"doctors"})
public class Specialization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @Setter
    private String name;

    @ManyToMany(mappedBy = "specializations")
    private Set<Doctor> doctors = new HashSet<>();

    public Specialization(String name) {
        this.name = name;
    }
}
