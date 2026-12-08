package com.github.kaslern.medicalclinic.patient;

import com.github.kaslern.medicalclinic.account.UserAccount;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "patients")
@ToString(exclude = {"idCardNo"})

public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private UserAccount userAccount;

    @Column(nullable = false, unique = true)
    @Setter
    private String idCardNo;
    @Column(nullable = false)
    @Setter
    private String firstName;
    @Column(nullable = false)
    @Setter
    private String lastName;
    @Column(nullable = false)
    @Setter
    private String phoneNumber;
    @Column(nullable = false)
    @Setter
    private LocalDate birthday;

    @Builder

    public Patient(UserAccount userAccount, String idCardNo, String firstName, String lastName,
                   String phoneNumber, LocalDate birthday) {
        this.userAccount = userAccount;
        this.idCardNo = idCardNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.birthday = birthday;
    }
}

