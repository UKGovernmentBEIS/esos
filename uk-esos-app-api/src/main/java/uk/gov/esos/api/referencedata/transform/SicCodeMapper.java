package uk.gov.esos.api.referencedata.transform;

import org.mapstruct.Mapper;

import uk.gov.esos.api.referencedata.domain.dto.SicCodeDTO;
import uk.gov.esos.api.referencedata.domain.SicCode;
import uk.gov.esos.api.common.transform.MapperConfig;

/**
 * The SIC code mapper.
 */
@Mapper(componentModel = "spring", config = MapperConfig.class)
public interface SicCodeMapper extends ReferenceDataMapper<SicCode, SicCodeDTO> {

}
