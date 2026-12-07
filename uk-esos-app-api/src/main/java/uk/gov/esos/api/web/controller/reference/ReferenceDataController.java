package uk.gov.esos.api.web.controller.reference;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import uk.gov.esos.api.referencedata.domain.dto.ReferenceDataDTO;
import uk.gov.esos.api.referencedata.domain.enumeration.ReferenceDataType;
import uk.gov.esos.api.referencedata.service.ReferenceDataService;
import uk.gov.esos.api.referencedata.service.ReferenceDataTypeServiceEnum;
import uk.gov.esos.api.referencedata.service.SicCodeService;
import uk.gov.esos.api.web.controller.exception.ErrorResponse;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static uk.gov.esos.api.web.constants.SwaggerApiInfo.INTERNAL_SERVER_ERROR;
import static uk.gov.esos.api.web.constants.SwaggerApiInfo.OK;

/**
 * Controller for reference data that are needed by the UI.
 */
@RestController
@Validated
@RequestMapping(path = "/v1.0/data")
@Tag(name = "Reference Data")
@SecurityRequirements
@RequiredArgsConstructor
public class ReferenceDataController {

    private final ApplicationContext context;
    private final SicCodeService sicCodeService;

    /**
     * Returns the reference data by type.
     *
     * @param types List of {@link ReferenceDataType}.
     * @return The map of reference data
     */
    @GetMapping
    @Operation(summary = "Retrieves reference data by type")
    @ApiResponse(responseCode = "200", description = OK, useReturnTypeSchema = true)
    @ApiResponse(responseCode = "500", description = INTERNAL_SERVER_ERROR, content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class))})
    public ResponseEntity<Map<ReferenceDataType, List<ReferenceDataDTO>>> getReferenceData(@Parameter(description = "The reference data types.")
                                                                                           @RequestParam List<ReferenceDataType> types) {

        Map<ReferenceDataType, List<ReferenceDataDTO>> referenceDataTypeListMap = new EnumMap<>(ReferenceDataType.class);

        types.forEach(referenceDataType -> {
            ReferenceDataTypeServiceEnum typeService = ReferenceDataTypeServiceEnum.resolve(referenceDataType);
            if(typeService == null) {
                return;
            }
            ReferenceDataService referenceDataService = context.getBean(typeService.getReferenceDataService());
            referenceDataTypeListMap.put(referenceDataType, typeService.getReferenceDataMapper().toDTOs(referenceDataService.getReferenceData()));
        });

        return new ResponseEntity<>(referenceDataTypeListMap, HttpStatus.OK);
    }

    /**
     * Returns the provided SIC codes that do not exist in the SIC code reference data.
     *
     * @param sicCodes the SIC codes to be validated
     * @return the invalid SIC codes, empty if all are valid
     */
    @PostMapping("/sic-codes")
    @Operation(summary = "Returns the provided SIC codes that are not valid. An empty list means that all codes are valid")
    @ApiResponse(responseCode = "200", description = OK, content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = String.class)))})
    @ApiResponse(responseCode = "500", description = INTERNAL_SERVER_ERROR, content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ErrorResponse.class))})
    public ResponseEntity<List<String>> getInvalidSicCodes(
        @RequestBody @NotEmpty @Parameter(description = "The SIC codes to be validated", required = true) List<String> sicCodes) {
        return new ResponseEntity<>(sicCodeService.getInvalidSicCodes(sicCodes), HttpStatus.OK);
    }
}
