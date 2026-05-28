package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.adapter.web.dto.request.CreatePartnerRequest;
import com.wastecoder.partners.adapter.web.dto.response.PartnerResponse;
import com.wastecoder.partners.application.port.in.CreatePartnerUseCase;
import com.wastecoder.partners.application.port.in.GetPartnerUseCase;
import com.wastecoder.partners.application.port.in.SearchNearestPartnerUseCase;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.PartnerId;
import com.wastecoder.partners.domain.geo.Point;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/partners")
@Tag(name = "Partner Endpoints",
        description = "Operations to register and search delivery partners (PDVs).")
public class PartnerController {

    private static final Logger log = LoggerFactory.getLogger(PartnerController.class);

    private final CreatePartnerUseCase createPartnerUseCase;
    private final GetPartnerUseCase getPartnerUseCase;
    private final SearchNearestPartnerUseCase searchNearestPartnerUseCase;

    public PartnerController(CreatePartnerUseCase createPartnerUseCase,
                             GetPartnerUseCase getPartnerUseCase,
                             SearchNearestPartnerUseCase searchNearestPartnerUseCase) {
        this.createPartnerUseCase = createPartnerUseCase;
        this.getPartnerUseCase = getPartnerUseCase;
        this.searchNearestPartnerUseCase = searchNearestPartnerUseCase;
    }

    @PostMapping
    @Operation(
            summary = "Register a new partner",
            description = "On success returns 201 Created with Location header and the created partner."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Partner created"),
            @ApiResponse(responseCode = "400", description = "Invalid payload"),
            @ApiResponse(responseCode = "409", description = "Document already registered")
    })
    public ResponseEntity<PartnerResponse> create(@Valid @RequestBody CreatePartnerRequest request) {
        log.info("Creating partner document={}", request.document());
        Partner partner = createPartnerUseCase.execute(request.toCommand());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(partner.id().value())
                .toUri();

        return ResponseEntity.created(location).body(PartnerResponse.from(partner));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Retrieve a partner by id",
            description = "Returns the partner matching the given id, or 404 when no partner exists with that id."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Partner found"),
            @ApiResponse(responseCode = "400", description = "Invalid id"),
            @ApiResponse(responseCode = "404", description = "Partner not found")
    })
    public ResponseEntity<PartnerResponse> getById(@PathVariable String id) {
        log.info("Looking up partner id={}", id);
        Partner partner = getPartnerUseCase.execute(new PartnerId(id));
        return ResponseEntity.ok(PartnerResponse.from(partner));
    }

    @GetMapping("/search")
    @Operation(
            summary = "Search for the nearest partner covering a point",
            description = "Returns the nearest partner whose coverage area contains the given point, " +
                    "or 404 when no partner covers it."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Partner found"),
            @ApiResponse(responseCode = "400", description = "Invalid coordinates"),
            @ApiResponse(responseCode = "404", description = "No partner covers the point")
    })
    public ResponseEntity<PartnerResponse> search(@RequestParam double lng, @RequestParam double lat) {
        log.info("Searching nearest partner lng={} lat={}", lng, lat);
        Partner partner = searchNearestPartnerUseCase.execute(new Point(lng, lat));
        return ResponseEntity.ok(PartnerResponse.from(partner));
    }
}
