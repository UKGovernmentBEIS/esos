package uk.gov.esos.api.web.controller.reference;

import jakarta.validation.Validation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.MethodValidationInterceptor;
import uk.gov.esos.api.common.exception.ErrorCode;
import uk.gov.esos.api.referencedata.domain.Country;
import uk.gov.esos.api.referencedata.domain.County;
import uk.gov.esos.api.referencedata.domain.enumeration.ReferenceDataType;
import uk.gov.esos.api.referencedata.service.CountryService;
import uk.gov.esos.api.referencedata.service.CountyService;
import uk.gov.esos.api.referencedata.service.SicCodeService;
import uk.gov.esos.api.web.controller.exception.ExceptionControllerAdvice;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.WARN)
class ReferenceDataControllerTest {

    public static final String REF_DATA_CONTROLLER_PATH = "/v1.0/data";

    @InjectMocks
    private ReferenceDataController referenceDataController;

    @Mock
    private ApplicationContext context;

    @Mock
    private CountryService countryService;
    @Mock
    private CountyService countyService;
    @Mock
    private SicCodeService sicCodeService;

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp() {
        ProxyFactory proxyFactory = new ProxyFactory(referenceDataController);
        proxyFactory.setProxyTargetClass(true);
        proxyFactory.addAdvice(new MethodValidationInterceptor(Validation.buildDefaultValidatorFactory().getValidator()));

        mockMvc = MockMvcBuilders.standaloneSetup(proxyFactory.getProxy())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build();
    }

    @Test
    void getReferenceData() throws Exception {
        when(context.getBean(CountryService.class)).thenReturn(countryService);
        when(context.getBean(CountyService.class)).thenReturn(countyService);

        List<Country> countries = buildCountries("GR", "IT");
        when(countryService.getReferenceData()).thenReturn(countries);
        List<County> counties = buildCounties("AAAA","BBBB");
        when(countyService.getReferenceData()).thenReturn(counties);

        mockMvc.perform(MockMvcRequestBuilders.get(REF_DATA_CONTROLLER_PATH)
                .param("types", ReferenceDataType.COUNTRIES.name(), ReferenceDataType.COUNTIES.name())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.COUNTRIES").exists())
                .andExpect(jsonPath("$.COUNTRIES").isArray())
                .andExpect(jsonPath("$.COUNTRIES").isNotEmpty())
                .andExpect(jsonPath("$.COUNTIES").exists())
                .andExpect(jsonPath("$.COUNTIES").isArray())
                .andExpect(jsonPath("$.COUNTIES").isNotEmpty());
    }

    @Test
    void getReferenceDataOnlyOne() throws Exception {
        when(context.getBean(CountryService.class)).thenReturn(countryService);
        when(context.getBean(CountyService.class)).thenReturn(countyService);

        List<Country> countries = buildCountries("GR", "IT");
        when(countryService.getReferenceData()).thenReturn(countries);

        mockMvc.perform(MockMvcRequestBuilders.get(REF_DATA_CONTROLLER_PATH)
                        .param("types", ReferenceDataType.COUNTRIES.name())
                        .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.COUNTRIES").exists())
                        .andExpect(jsonPath("$.COUNTIES").doesNotExist());
    }

    @Test
    void getInvalidSicCodes() {
        List<String> sicCodes = List.of("01110", "12345");

        when(sicCodeService.getInvalidSicCodes(sicCodes)).thenReturn(List.of("12345"));

        ResponseEntity<List<String>> response = referenceDataController.getInvalidSicCodes(sicCodes);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of("12345"), response.getBody());

        verify(sicCodeService, times(1)).getInvalidSicCodes(sicCodes);
    }

    @Test
    void getInvalidSicCodes_mockMvc() throws Exception {
        List<String> sicCodes = List.of("01110", "12345");

        when(sicCodeService.getInvalidSicCodes(sicCodes)).thenReturn(List.of("12345"));

        mockMvc.perform(MockMvcRequestBuilders.post(REF_DATA_CONTROLLER_PATH + "/sic-codes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[\"01110\", \"12345\"]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0]").value("12345"));

        verify(sicCodeService, times(1)).getInvalidSicCodes(sicCodes);
    }

    @Test
    void getInvalidSicCodes_empty_list_bad_request() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post(REF_DATA_CONTROLLER_PATH + "/sic-codes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.PARAMETERS_VALIDATION.getCode()));

        verifyNoInteractions(sicCodeService);
    }

    private List<Country> buildCountries(String... countryCodes) {
        return Arrays.stream(countryCodes).map(countryCode -> Country.builder()
                .code(countryCode)
                .name(countryCode + "_name")
                .officialName(countryCode + "_official").build())
                .collect(Collectors.toList());
    }

    private List<County> buildCounties(String... countyNames) {
        return Arrays.stream(countyNames)
                .map(countyName -> new County((long)Objects.hash(countyName), countyName))
                .collect(Collectors.toList());
    }
}
