package com.wastecoder.partners.adapter.web.dto.request;

import com.wastecoder.partners.application.viewmodel.CreatePartnerCommand;
import com.wastecoder.partners.domain.Document;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreatePartnerRequest(

        @NotBlank(message = "tradingName must not be blank")
        @Size(max = 120, message = "tradingName must be at most 120 characters")
        @Schema(example = "Adega da Cerveja - Pinheiros")
        String tradingName,

        @NotBlank(message = "ownerName must not be blank")
        @Size(max = 120, message = "ownerName must be at most 120 characters")
        @Schema(example = "Zé da Silva")
        String ownerName,

        @NotBlank(message = "document must not be blank")
        @Schema(example = "1432132123891/0001")
        String document,

        @NotNull(message = "coverageArea must not be null")
        @Valid
        MultiPolygonRequest coverageArea,

        @NotNull(message = "address must not be null")
        @Valid
        PointRequest address

) {

    public CreatePartnerCommand toCommand() {
        return new CreatePartnerCommand(
                tradingName,
                ownerName,
                new Document(document),
                coverageArea.toMultiPolygon(),
                address.toPoint()
        );
    }
}
