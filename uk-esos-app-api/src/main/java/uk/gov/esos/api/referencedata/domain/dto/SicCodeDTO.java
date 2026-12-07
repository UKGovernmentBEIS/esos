package uk.gov.esos.api.referencedata.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The SIC code DTO.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SicCodeDTO implements ReferenceDataDTO {

    /** The SIC code. */
    private String code;

    /** The SIC code name. */
    private String name;
}
