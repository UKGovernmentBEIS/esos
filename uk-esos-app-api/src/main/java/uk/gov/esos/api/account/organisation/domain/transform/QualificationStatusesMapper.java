package uk.gov.esos.api.account.organisation.domain.transform;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.Mapping;

import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.account.organisation.domain.dto.QualificationStatusDTO;
import uk.gov.esos.api.common.transform.MapperConfig;

@org.mapstruct.Mapper(
    componentModel = "spring",
    config = MapperConfig.class
)
public interface QualificationStatusesMapper {

    @Mapping(target = "account", source = "account")
    @Mapping(target = "id", ignore = true)
    QualificationStatus toQualificationStatus(QualificationStatusDTO status, OrganisationAccount account);

    default List<QualificationStatus> toQualificationStatusList(List<QualificationStatusDTO> statuses, OrganisationAccount account) {
        if (statuses == null) {
            return null;
        }
        return statuses.stream()
            .map(status -> toQualificationStatus(status, account))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    QualificationStatusDTO toQualificationStatusDTO(QualificationStatus status);

    List<QualificationStatusDTO> toQualificationStatusDTOList(List<QualificationStatus> statuses);
}
