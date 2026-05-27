package com.wastecoder.partners.application.usecase;

import com.wastecoder.partners.application.port.out.PartnerRepository;
import com.wastecoder.partners.domain.Partner;
import com.wastecoder.partners.domain.exception.NoPartnerCoversPointException;
import com.wastecoder.partners.domain.geo.Point;
import com.wastecoder.partners.testsupport.mother.PartnerMother;
import com.wastecoder.partners.testsupport.mother.PointMother;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchNearestPartnerUseCaseImplTest {

    @Mock
    private PartnerRepository repository;

    private SearchNearestPartnerUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new SearchNearestPartnerUseCaseImpl(repository);
    }

    @Test
    @DisplayName("GIVEN repository returns a partner covering the point WHEN executing search-nearest THEN returns that partner")
    void shouldReturnPartnerProducedByRepository() {
        // Given
        Point point = PointMother.aValidPoint();
        Partner stored = PartnerMother.aValidPartner();
        when(repository.findNearestCoveringPoint(point)).thenReturn(Optional.of(stored));

        // When
        Partner result = Assertions.assertDoesNotThrow(() -> useCase.execute(point));

        // Then
        assertThat(result).isSameAs(stored);
    }

    @Test
    @DisplayName("GIVEN no partner covers the point WHEN executing search-nearest THEN throws NoPartnerCoversPointException carrying longitude and latitude")
    void shouldThrowNoPartnerCoversPointWhenRepositoryReturnsEmpty() {
        // Given
        Point point = PointMother.aValidPoint();
        when(repository.findNearestCoveringPoint(point)).thenReturn(Optional.empty());

        // When / Then
        NoPartnerCoversPointException exception = Assertions.assertThrows(
                NoPartnerCoversPointException.class,
                () -> useCase.execute(point)
        );
        assertThat(exception.longitude()).isEqualTo(PointMother.DEFAULT_LONGITUDE);
        assertThat(exception.latitude()).isEqualTo(PointMother.DEFAULT_LATITUDE);
    }
}
