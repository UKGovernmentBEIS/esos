package uk.gov.esos.api.referencedata.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The SIC code entity reference data (UK SIC 2007, 5-digit level, published by ONS).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "ref_sic_code")
public class SicCode implements ReferenceData {

    /** The SIC code. */
    @Id
    @EqualsAndHashCode.Include()
    @Column(name = "code")
    @NotBlank
    private String code;

    /** The SIC code name. */
    @Column(name = "name")
    @NotBlank
    private String name;
}
