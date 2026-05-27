package com.wastecoder.partners.adapter.web;

import com.wastecoder.partners.adapter.web.dto.request.CreatePartnerRequest;
import com.wastecoder.partners.adapter.web.dto.response.PartnerResponse;
import com.wastecoder.partners.application.port.in.CreatePartnerUseCase;
import com.wastecoder.partners.domain.Partner;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/partners")
@Tag(name = "Partner Endpoints",
        description = "Operations to register and search delivery partners (PDVs).")
public class PartnerController {

    private final CreatePartnerUseCase createPartnerUseCase;

    public PartnerController(CreatePartnerUseCase createPartnerUseCase) {
        this.createPartnerUseCase = createPartnerUseCase;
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
        Partner partner = createPartnerUseCase.execute(request.toCommand());

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(partner.id().value())
                .toUri();

        return ResponseEntity.created(location).body(PartnerResponse.from(partner));
    }
}
