package uk.gov.esos.api.mireport.organisation.actionplansubmitteddata;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.testcontainers.junit.jupiter.Testcontainers;
import uk.gov.esos.api.AbstractContainerBaseTest;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccount;
import uk.gov.esos.api.account.organisation.domain.OrganisationAccountStatus;
import uk.gov.esos.api.common.domain.Phase;
import uk.gov.esos.api.account.organisation.domain.QualificationStatus;
import uk.gov.esos.api.common.domain.CountyAddress;
import uk.gov.esos.api.common.domain.enumeration.AccountType;
import uk.gov.esos.api.competentauthority.CompetentAuthorityEnum;
import uk.gov.esos.api.mireport.common.actionplansubmitteddata.ActionPlanCustomRepository;
import uk.gov.esos.api.mireport.common.domain.dto.ReportingSearchCriteria;
import uk.gov.esos.api.mireport.common.actionplansubmitteddata.ActionPlanSearchResults;
import uk.gov.esos.api.mireport.common.actionplansubmitteddata.ActionPlanSearchResultsInfo;
import uk.gov.esos.api.reporting.actionplan.common.domain.ActionPlanEntity;
import uk.gov.esos.api.reporting.noc.common.domain.NocEntity;
import uk.gov.esos.api.workflow.WorkflowEngineType;
import uk.gov.esos.api.workflow.request.core.domain.Request;
import uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus.COMPLETED;
import static uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestStatus.WITHDRAWN;
import static uk.gov.esos.api.workflow.request.core.domain.enumeration.RequestType.ORGANISATION_ACCOUNT_OPENING;

@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Testcontainers
@DataJpaTest
@Import({ObjectMapper.class, ActionPlanCustomRepositoryImpl.class})
class ActionPlanCustomRepositoryImplIT extends AbstractContainerBaseTest {

    @Autowired
    private ActionPlanCustomRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void findAll_phase3() {

        final ReportingSearchCriteria searchCriteria = ReportingSearchCriteria.builder()
                .accountType(AccountType.ORGANISATION)
                .phase(Phase.PHASE_3)
                .build();
        ActionPlanEntity actionPlanEntity = createActionPlanRelatedReportData(1, COMPLETED);

        final ActionPlanSearchResults expected = ActionPlanSearchResults.builder()
                .actionPlanSearchResultsInfos(List.of(
                        ActionPlanSearchResultsInfo.builder()
                                .actionPlanId(actionPlanEntity.getId())
                                .nocId("NOC000" + 1)
                                .organisationName("Organisation name1")
                                .registrationNumber("RN707391")
                                .actionPlanSubmitDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                                .nocSubmitDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                                .location(CompetentAuthorityEnum.ENGLAND)
                                .actionPlanContainer(actionPlanEntity.getActionPlanContainer())
                                .build()
                ))
                .build();

        // Invoke
        ActionPlanSearchResults actual = repository.findAll(entityManager, searchCriteria);

        // Verify
        assertThat(actual).isEqualTo(expected);

    }

    @Test
    void findAll_excludes_withdrawn_action_plan() {
        createActionPlanRelatedReportData(1, COMPLETED);
        createActionPlanRelatedReportData(2, WITHDRAWN);

        ActionPlanSearchResults actual = repository.findAll(entityManager, phase3SearchCriteria());

        assertThat(actual.getActionPlanSearchResultsInfos())
                .extracting(ActionPlanSearchResultsInfo::getActionPlanId)
                .containsExactly("AP0001");
    }

    @ParameterizedTest
    @EnumSource(value = RequestStatus.class, names = {"COMPLETED", "WITHDRAWN"}, mode = EnumSource.Mode.EXCLUDE)
    void findAll_excludes_action_plan_not_completed(RequestStatus status) {
        createActionPlanRelatedReportData(1, status);

        ActionPlanSearchResults actual = repository.findAll(entityManager, phase3SearchCriteria());

        assertThat(actual.getActionPlanSearchResultsInfos()).isEmpty();
    }

    @Test
    void findAll_includes_action_plan_reverted_from_withdrawn_to_completed() {
        createActionPlanRelatedReportData(1, WITHDRAWN);
        entityManager.flush();

        assertThat(repository.findAll(entityManager, phase3SearchCriteria()).getActionPlanSearchResultsInfos())
                .isEmpty();

        entityManager.find(Request.class, "AP0001").setStatus(COMPLETED);
        entityManager.flush();

        assertThat(repository.findAll(entityManager, phase3SearchCriteria()).getActionPlanSearchResultsInfos())
                .extracting(ActionPlanSearchResultsInfo::getActionPlanId)
                .containsExactly("AP0001");
    }

    private ReportingSearchCriteria phase3SearchCriteria() {
        return ReportingSearchCriteria.builder()
                .accountType(AccountType.ORGANISATION)
                .phase(Phase.PHASE_3)
                .build();
    }

    private ActionPlanEntity createActionPlanRelatedReportData(long accountId, RequestStatus apRequestStatus) {
        OrganisationAccount organisationAccount = OrganisationAccount.builder()
                .id(accountId)
                .name("Organisation name" + accountId)
                .competentAuthority(CompetentAuthorityEnum.ENGLAND)
                .accountType(AccountType.ORGANISATION)
                .registrationNumber("RN70739" + accountId)
                .status(OrganisationAccountStatus.LIVE)
                .address(CountyAddress.builder()
                        .line1("Line 1")
                        .city("City")
                        .county("County")
                        .postcode("postcode")
                        .build())
                .location(CompetentAuthorityEnum.ENGLAND)
                .organisationId("ORG00000" + accountId)
                .build();

        organisationAccount.setQualificationStatuses(new ArrayList<>(List.of(
                QualificationStatus.builder().account(organisationAccount).phase(Phase.PHASE_3).qualified(true).build(),
                QualificationStatus.builder().account(organisationAccount).phase(Phase.PHASE_4).qualified(true).build())));

        ActionPlanEntity actionPlanEntity = ActionPlanEntity.builder()
                .id("AP000" + accountId)
                .accountId(accountId)
                .phase(Phase.PHASE_3)
                .build();

        NocEntity nocEntity = NocEntity.builder()
                .id("NOC000" + accountId)
                .accountId(accountId)
                .phase(Phase.PHASE_3)
                .build();

        Request apRequest = Request.builder()
                .id("AP000" + accountId)
                .engine(WorkflowEngineType.CAMUNDA)
                .type(ORGANISATION_ACCOUNT_OPENING)
                .status(apRequestStatus)
                .creationDate(LocalDateTime.now())
                .submissionDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        Request nocRequest = Request.builder()
                .id("NOC000" + accountId)
                .engine(WorkflowEngineType.CAMUNDA)
                .type(ORGANISATION_ACCOUNT_OPENING)
                .status(COMPLETED)
                .creationDate(LocalDateTime.now())
                .submissionDate(LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))
                .build();

        entityManager.persist(organisationAccount);

        entityManager.persist(actionPlanEntity);

        entityManager.persist(nocEntity);

        entityManager.persist(apRequest);

        entityManager.persist(nocRequest);

        return actionPlanEntity;
    }

}
