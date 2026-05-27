package com.wastecoder.partners.adapter.seed.dto;

import java.util.List;

public record SampleMultiPolygonJson(String type, List<List<List<List<Double>>>> coordinates) {
}
