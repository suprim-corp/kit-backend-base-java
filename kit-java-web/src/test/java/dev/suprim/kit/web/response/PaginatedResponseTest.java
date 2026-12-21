package dev.suprim.kit.web.response;

import dev.suprim.kit.exception.ApiStatus;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaginatedResponseTest {

    @Test
    void defaultConstructor_setsDefaults() {
        PaginatedResponse<String> response = new PaginatedResponse<>();

        assertEquals(ApiStatus.SUCCESS.getCode(), response.code());
        assertEquals(ApiStatus.SUCCESS.getMessage(), response.message());
        assertTrue(response.data().isEmpty());
        assertNotNull(response.pagination());
        assertEquals(0, response.pagination().total());
        assertEquals(0, response.pagination().totalPages());
        assertEquals(1, response.pagination().page());
        assertEquals(20, response.pagination().size());
        assertTrue(response.pagination().last());
        assertTrue(response.pagination().first());
        assertTrue(response.pagination().empty());
        assertEquals(0, response.pagination().currentPageCount());
        assertTrue(response.pagination().sorting().isEmpty());
    }

    @Test
    void dataAndTotalConstructor_setsBasicPagination() {
        List<String> data = List.of("a", "b", "c");
        PaginatedResponse<String> response = new PaginatedResponse<>(data, 100);

        assertEquals(ApiStatus.SUCCESS.getCode(), response.code());
        assertEquals(3, response.data().size());
        assertEquals(100, response.pagination().total());
        assertEquals(5, response.pagination().totalPages());
        assertEquals(1, response.pagination().page());
        assertEquals(20, response.pagination().size());
        assertTrue(response.pagination().first());
        assertFalse(response.pagination().last());
        assertFalse(response.pagination().empty());
        assertEquals(20, response.pagination().currentPageCount());
    }

    @Test
    void dataAndTotalConstructor_handlesNullData() {
        PaginatedResponse<String> response = new PaginatedResponse<>(null, 0);

        assertNotNull(response.data());
        assertTrue(response.data().isEmpty());
        assertEquals(0, response.pagination().totalPages());
        assertTrue(response.pagination().empty());
        assertTrue(response.pagination().last());
    }

    @Test
    void pageableConstructor_calculatesPagination() {
        List<String> data = List.of("item1", "item2");
        Pageable pageable = PageRequest.of(0, 10);

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 25, pageable);

        assertEquals(ApiStatus.SUCCESS.getCode(), response.code());
        assertEquals(2, response.data().size());
        assertEquals(25, response.pagination().total());
        assertEquals(3, response.pagination().totalPages());
        assertEquals(10, response.pagination().size());
        assertEquals(1, response.pagination().page());
        assertEquals(10, response.pagination().currentPageCount());
        assertTrue(response.pagination().first());
        assertFalse(response.pagination().last());
        assertFalse(response.pagination().empty());
    }

    @Test
    void pageableConstructor_convertsZeroBasedPageToFirstBasedPage() {
        Pageable pageable = PageRequest.of(1, 10);

        PaginatedResponse<String> response = new PaginatedResponse<>(List.of(), 25, pageable);

        assertEquals(2, response.pagination().page());
        assertFalse(response.pagination().first());
        assertFalse(response.pagination().last());
        assertEquals(10, response.pagination().currentPageCount());
    }

    @Test
    void pageableConstructor_detectsLastPage() {
        List<String> data = List.of("item1");
        Pageable pageable = PageRequest.of(3, 10);

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 25, pageable);

        assertTrue(response.pagination().last());
        assertFalse(response.pagination().first());
        assertEquals(4, response.pagination().page());
        assertEquals(0, response.pagination().currentPageCount());
    }

    @Test
    void pageableConstructor_handlesEmptyResult() {
        List<String> data = List.of();
        Pageable pageable = PageRequest.of(0, 10);

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 0, pageable);

        assertTrue(response.pagination().empty());
        assertEquals(0, response.pagination().total());
        assertEquals(0, response.pagination().totalPages());
        assertEquals(0, response.pagination().currentPageCount());
        assertTrue(response.pagination().last());
        assertTrue(response.pagination().first());
    }

    @Test
    void pageableConstructor_handlesSorting() {
        List<String> data = List.of("a");
        Pageable pageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "name"));

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 10, pageable);

        assertFalse(response.pagination().sorting().isEmpty());
        assertEquals("name;DESC", response.pagination().sorting().get(0));
    }

    @Test
    void fullConstructor_setsAllFields() {
        List<Integer> data = List.of(1, 2, 3);
        Pageable pageable = PageRequest.of(1, 5);

        PaginatedResponse<Integer> response = new PaginatedResponse<>(
                ApiStatus.SUCCESS,
                "Custom message",
                data,
                50,
                pageable
        );

        assertEquals(ApiStatus.SUCCESS.getCode(), response.code());
        assertEquals("Custom message", response.message());
        assertEquals(3, response.data().size());
        assertEquals(50, response.pagination().total());
        assertEquals(10, response.pagination().totalPages());
        assertEquals(2, response.pagination().page());
        assertFalse(response.pagination().first());
        assertFalse(response.pagination().last());
        assertEquals(5, response.pagination().currentPageCount());
    }

    @Test
    void pagination_handlesSmallPageSize() {
        List<String> data = List.of("a");
        Pageable pageable = PageRequest.of(0, 1);

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 5, pageable);

        assertEquals(5, response.pagination().totalPages());
        assertEquals(1, response.pagination().size());
        assertEquals(1, response.pagination().currentPageCount());
    }

    @Test
    void pagination_handlesZeroPageSize_usesDefault() {
        List<String> data = List.of("a", "b");
        Pageable pageable = mock(Pageable.class);
        when(pageable.getPageSize()).thenReturn(0);
        when(pageable.getPageNumber()).thenReturn(1);
        when(pageable.getSort()).thenReturn(Sort.unsorted());

        PaginatedResponse<String> response = new PaginatedResponse<>(data, 40, pageable);

        assertEquals(20, response.pagination().size());
        assertEquals(2, response.pagination().totalPages());
        assertEquals(2, response.pagination().page());
        assertEquals(20, response.pagination().currentPageCount());
        assertTrue(response.pagination().last());
    }

    @Test
    void pageableConstructor_throwsForNullPageable() {
        assertThrows(
                NullPointerException.class,
                () -> new PaginatedResponse<>(List.of(), 10, null)
        );
    }

    @Test
    void pageableConstructor_throwsForNegativeTotal() {
        Pageable pageable = PageRequest.of(0, 10);

        assertThrows(
                IllegalArgumentException.class,
                () -> new PaginatedResponse<>(List.of(), -1, pageable)
        );
    }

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
}
