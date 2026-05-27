package com.wastecoder.partners.adapter.seed.dto;

public record SamplePartnerJson(
        String id,
        String tradingName,
        String ownerName,
        String document,
        SampleMultiPolygonJson coverageArea,
        SamplePointJson address
) {
}
