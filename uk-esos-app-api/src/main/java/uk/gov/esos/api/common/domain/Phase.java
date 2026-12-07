package uk.gov.esos.api.common.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Phase {
    PHASE_3("P3"),
    PHASE_4("P4");

    private final String code;
}
