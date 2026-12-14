package com.antasena.patient.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "patient",
        uniqueConstraints = @UniqueConstraint(name = "uk_patient_pid", columnNames = "pid"),
        indexes = {
                @Index(name = "idx_patient_active_last_name_key", columnList = "record_status,last_name_key"),
                @Index(name = "idx_patient_active_first_name_key", columnList = "record_status,first_name_key"),
                @Index(name = "idx_patient_active_name_sort", columnList = "record_status,last_name,first_name"),
                @Index(name = "idx_patient_identity_lookup", columnList = "record_status,last_name_key,first_name_key,date_of_birth")
        }
)
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "pid", nullable = false, updatable = false, length = 20)
    private String pid;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "first_name_key", nullable = false, length = 100)
    private String firstNameKey;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "last_name_key", nullable = false, length = 100)
    private String lastNameKey;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 10)
    private Gender gender;

    @Column(name = "phone_number", nullable = false, length = 32)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "record_status", nullable = false, length = 10)
    private RecordStatus recordStatus = RecordStatus.ACTIVE;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToOne(mappedBy = "patient", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY, optional = false)
    private PatientAddress address;

    @OneToMany(mappedBy = "patient", fetch = FetchType.LAZY)
    private List<PatientNote> notes = new ArrayList<>();

    protected Patient() {
    }

    public Patient(String pid, String firstName, String lastName, LocalDate dateOfBirth, Gender gender, String phoneNumber) {
        this.pid = pid;
        this.firstName = firstName;
        this.firstNameKey = PatientNameNormalizer.normalize(firstName);
        this.lastName = lastName;
        this.lastNameKey = PatientNameNormalizer.normalize(lastName);
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (recordStatus == null) {
            recordStatus = RecordStatus.ACTIVE;
        }
        synchronizeNameKeys();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
        synchronizeNameKeys();
    }

    public UUID getId() {
        return id;
    }

    public String getPid() {
        return pid;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        this.firstNameKey = PatientNameNormalizer.normalize(firstName);
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        this.lastNameKey = PatientNameNormalizer.normalize(lastName);
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public RecordStatus getRecordStatus() {
        return recordStatus;
    }

    public void setRecordStatus(RecordStatus recordStatus) {
        this.recordStatus = recordStatus;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public PatientAddress getAddress() {
        return address;
    }

    public List<PatientNote> getNotes() {
        return notes;
    }

    public void setAddress(PatientAddress address) {
        if (this.address != null && this.address != address) {
            this.address.setPatient(null);
        }
        this.address = address;
        if (address != null && address.getPatient() != this) {
            address.setPatient(this);
        }
    }

    private void synchronizeNameKeys() {
        firstNameKey = PatientNameNormalizer.normalize(firstName);
        lastNameKey = PatientNameNormalizer.normalize(lastName);
    }
}
