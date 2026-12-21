package dev.suprim.kit.web.response;

import dev.suprim.kit.exception.ApiStatus;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaginatedResponseBuilderTest {

    @Test
    void builder_setsDefaultsAndNormalizesPagination() {
        PaginatedResponse<String> response = PaginatedResponse.<String>builder()
                .data(List.of("a"))
                .build();

        assertEquals(ApiStatus.SUCCESS.getCode(), response.code());
        assertEquals(ApiStatus.SUCCESS.getMessage(), response.message());
        assertEquals(List.of("a"), response.data());
        assertEquals(0, response.pagination().total());
        assertTrue(response.pagination().empty());
    }

    @Test
    void builder_paginationInfoNormalizesDefaults() {
        PaginatedResponse.PaginationInfo pagination = PaginatedResponse.PaginationInfo.builder()
                .build();

        assertEquals(0, pagination.total());
        assertEquals(0, pagination.currentPageCount());
        assertEquals(0, pagination.totalPages());
        assertEquals(1, pagination.page());
        assertEquals(20, pagination.size());
        assertTrue(pagination.sorting().isEmpty());
        assertTrue(pagination.first());
        assertTrue(pagination.last());
        assertTrue(pagination.empty());
    }

    @Test
    void builder_paginationInfoDerivesMissingPaginationMetadata() {
        PaginatedResponse.PaginationInfo pagination = PaginatedResponse.PaginationInfo.builder()
                .total(50)
                .size(10)
                .page(2)
                .build();

        assertEquals(5, pagination.totalPages());
        assertEquals(10, pagination.currentPageCount());
        assertFalse(pagination.first());
        assertFalse(pagination.last());
        assertFalse(pagination.empty());
    }

    @Test
    void builder_paginationInfoRejectsNegativeTotal() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PaginatedResponse.PaginationInfo.builder()
                        .total(-1)
                        .build()
        );
    }

    @Test
    void builder_paginationInfoSetsFields() {
        PaginatedResponse.PaginationInfo pagination = PaginatedResponse.PaginationInfo.builder()
                .total(25)
                .currentPageCount(10)
                .totalPages(3)
                .page(1)
                .size(10)
                .last(false)
                .first(true)
                .empty(false)
                .sorting(List.of("name;DESC"))
                .build();

        assertEquals(25, pagination.total());
        assertEquals(10, pagination.currentPageCount());
        assertEquals(3, pagination.totalPages());
        assertEquals(1, pagination.page());
        assertEquals(List.of("name;DESC"), pagination.sorting());
    }

    @Test
    void responseData_isImmutable() {
        PaginatedResponse<String> response = new PaginatedResponse<>(List.of("a"), 1);

        assertThrows(
                UnsupportedOperationException.class,
                () -> response.data().add("b")
        );
    }

    @Test
    void nullMessageWithErrorCode_usesStatusMessage() {
        PaginatedResponse<String> response = new PaginatedResponse<>(
                ApiStatus.NOT_FOUND,
                null,
                List.of(),
                0,
                PageRequest.of(0, 10)
        );

        assertEquals(ApiStatus.NOT_FOUND.getCode(), response.code());
        assertEquals(ApiStatus.NOT_FOUND.getMessage(), response.message());
    }

    @Test
    void nullMessageWithUnknownCode_keepsNull() {
        PaginatedResponse<String> response = PaginatedResponse.<String>builder()
                .code(999)
                .data(List.of())
                .build();

        assertEquals(999, response.code());
        assertNull(response.message());
    }
}
