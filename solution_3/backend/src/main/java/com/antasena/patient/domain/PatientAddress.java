package com.antasena.patient.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity
@Table(name = "patient_address")
public class PatientAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false, unique = true, foreignKey = @ForeignKey(name = "fk_patient_address_patient"))
    private Patient patient;

    @Column(name = "address_line", nullable = false, length = 255)
    private String addressLine;

    @Column(name = "suburb", nullable = false, length = 100)
    private String suburb;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "state_code", referencedColumnName = "code", nullable = false, foreignKey = @ForeignKey(name = "fk_patient_address_state"))
    private State state;

    @Column(name = "postcode", nullable = false, length = 4)
    private String postcode;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    protected PatientAddress() {
    }

    public PatientAddress(String addressLine, String suburb, State state, String postcode) {
        this.addressLine = addressLine;
        this.suburb = suburb;
        this.state = state;
        this.postcode = postcode;
    }

    public UUID getId() {
        return id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine;
    }

    public String getSuburb() {
        return suburb;
    }

    public void setSuburb(String suburb) {
        this.suburb = suburb;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(String postcode) {
        this.postcode = postcode;
    }

    public long getVersion() {
        return version;
    }
}
