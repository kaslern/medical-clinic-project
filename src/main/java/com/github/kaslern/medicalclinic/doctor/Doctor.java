package com.github.kaslern.medicalclinic.doctor;

import com.github.kaslern.medicalclinic.account.UserAccount;
import com.github.kaslern.medicalclinic.specialization.Specialization;
import com.github.kaslern.medicalclinic.facility.Facility;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "doctors")
@ToString(exclude = {"specializations", "facilities"})
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private UserAccount userAccount;

    @Setter
    @Column(nullable = false)
    String firstName;

    @Setter
    @Column(nullable = false)
    String lastName;

    @ManyToMany
    @JoinTable(
            name = "doctor_specializations",
            joinColumns = @JoinColumn(name = "doctor_id"),
            inverseJoinColumns = @JoinColumn(name = "specialization_id")
    )
    private Set<Specialization> specializations = new HashSet<>();

    @ManyToMany(mappedBy = "doctors")
    private Set<Facility> facilities = new HashSet<>();

    public Doctor(UserAccount userAccount, String firstName, String lastName) {
        this.userAccount = userAccount;
        this.firstName = firstName;
        this.lastName = lastName;
    }

    public void addSpecialization(Specialization specialization) {
    specializations.add(specialization);
    specialization.getDoctors().add(this);
    }

    public void removeSpecialization(Specialization specialization) {
    specializations.remove(specialization);
    specialization.getDoctors().remove(this);
    }
}
