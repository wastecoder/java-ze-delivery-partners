package com.wastecoder.partners.domain;

import com.wastecoder.partners.domain.geo.MultiPolygon;
import com.wastecoder.partners.domain.geo.Point;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record Partner(

        @NotNull(message = "id must not be null")
        PartnerId id,

        @NotBlank(message = "tradingName must not be blank")
        @Size(max = 120, message = "tradingName must be at most 120 characters")
        String tradingName,

        @NotBlank(message = "ownerName must not be blank")
        @Size(max = 120, message = "ownerName must be at most 120 characters")
        String ownerName,

        @NotNull(message = "document must not be null")
        Document document,

        @NotNull(message = "coverageArea must not be null")
        MultiPolygon coverageArea,

        @NotNull(message = "address must not be null")
        Point address
) { }
