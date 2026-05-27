package com.wastecoder.partners.adapter.web.dto.request;

import com.wastecoder.partners.domain.geo.Point;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record PointRequest(

        @NotBlank(message = "type must not be blank")
        @Pattern(regexp = "^Point$", message = "type must be 'Point'")
        @Schema(example = "Point")
        String type,

        @NotNull(message = "coordinates must not be null")
        @Size(min = 2, max = 2, message = "coordinates must contain exactly [longitude, latitude]")
        @Schema(example = "[-46.57421, -21.785741]")
        List<Double> coordinates

) {

    public Point toPoint() {
        return new Point(coordinates.get(0), coordinates.get(1));
    }
}
