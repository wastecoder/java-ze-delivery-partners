package com.wastecoder.partners.adapter.seed.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record SamplePartnersFile(
        @JsonProperty("pdvs") List<SamplePartnerJson> partners
) {
}
