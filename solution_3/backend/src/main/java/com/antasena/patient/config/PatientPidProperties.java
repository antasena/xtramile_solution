package com.antasena.patient.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.regex.Pattern;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "patient.pid")
public class PatientPidProperties {

    @NotBlank
    private String prefix = "P";

    @Min(1)
    private int digits = 6;

    public String getPrefix() {
        return prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public int getDigits() {
        return digits;
    }

    public void setDigits(int digits) {
        this.digits = digits;
    }

    public Pattern pattern() {
        return Pattern.compile(Pattern.quote(prefix) + "\\d{" + digits + "}", Pattern.CASE_INSENSITIVE);
    }

    public String format(long sequenceValue) {
        return prefix + ("%0" + digits + "d").formatted(sequenceValue);
    }
}
