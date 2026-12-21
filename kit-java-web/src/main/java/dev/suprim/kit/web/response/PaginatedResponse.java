package dev.suprim.kit.web.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import dev.suprim.kit.exception.ApiStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Objects;

import static java.util.Objects.isNull;

@Builder
public record PaginatedResponse<T>(
		@Schema(description = "Response code", example = "200") int code,

		@Schema(description = "Response message", example = "OK") String message,

		@Schema(description = "Response data") List<T> data,

		@Schema(description = "Pagination information") PaginationInfo pagination
) {
	private static final int DEFAULT_PAGE_SIZE = 20;
	private static final int FIRST_PAGE = 1;

	public PaginatedResponse {
		if (isNull(data)) {
			data = List.of();
		} else {
			data = List.copyOf(data);
		}
		if (isNull(pagination)) {
			pagination = PaginationInfo.emptyPagination();
		}
		if (code == 0) {
			code = ApiStatus.SUCCESS.getCode();
		}
		if (isNull(message)) {
			message = ApiStatus.get(code)
					.map(ApiStatus::getMessage)
					.orElse(null);
		}
	}

	@Builder
	public record PaginationInfo(
			@Schema(description = "Total number of items", example = "100") long total,

			@Schema(description = "Number of items on the current page", example = "10")
			@JsonProperty("current_page") long currentPageCount,

			@Schema(description = "Total number of pages", example = "10")
			@JsonProperty("total_page") int totalPages,

			@Schema(description = "Current page number (1-based)", example = "1") int page,

			@Schema(description = "Number of items per page", example = "10") int size,

			@Schema(description = "Is last page", example = "false") boolean last,

			@Schema(description = "Is first page", example = "true") boolean first,

			@Schema(description = "Is empty result", example = "false") boolean empty,

			@Schema(description = "Sorting information", example = "[\"name;DESC\"]")
			List<String> sorting
	) {
		public PaginationInfo {
			if (total < 0) {
				throw new IllegalArgumentException("total must not be negative");
			}
			if (isNull(sorting)) {
				sorting = List.of();
			} else {
				sorting = List.copyOf(sorting);
			}
			currentPageCount = Math.max(currentPageCount, 0);
			totalPages = Math.max(totalPages, 0);
			page = Math.max(page, FIRST_PAGE);
			size = size < 1 ? DEFAULT_PAGE_SIZE : size;
			if (totalPages == 0 && total > 0) {
				totalPages = (int) Math.ceil((double) total / size);
			}
			if (currentPageCount == 0 && total > 0) {
				currentPageCount = itemsOnPage(total, page, size);
			}
			empty = total == 0;
			first = page == FIRST_PAGE;
			last = totalPages == 0 || page >= totalPages;
		}

		public static PaginationInfo emptyPagination() {
			return PaginationInfo.builder()
					.total(0)
					.currentPageCount(0)
					.totalPages(0)
					.page(FIRST_PAGE)
					.size(DEFAULT_PAGE_SIZE)
					.last(true)
					.first(true)
					.empty(true)
					.sorting(List.of())
					.build();
		}
	}

	public PaginatedResponse() {
		this(
				ApiStatus.SUCCESS.getCode(),
				ApiStatus.SUCCESS.getMessage(),
				List.of(),
				PaginationInfo.emptyPagination()
		);
	}

	public PaginatedResponse(List<T> data, long total) {
		this(
				ApiStatus.SUCCESS.getCode(),
				ApiStatus.SUCCESS.getMessage(),
				data,
				calculatePaginationInfo(
						total,
						FIRST_PAGE,
						DEFAULT_PAGE_SIZE,
						List.of()
				)
		);
	}

	public PaginatedResponse(List<T> data, long total, Pageable pageable) {
		this(
				ApiStatus.SUCCESS.getCode(),
				ApiStatus.SUCCESS.getMessage(),
				data,
				calculatePaginationInfo(total, pageable)
		);
	}

	public PaginatedResponse(
			ApiStatus code,
			String message,
			List<T> data,
			long total,
			Pageable pageable
	) {
		this(
				code.getCode(),
				message,
				data,
				calculatePaginationInfo(total, pageable)
		);
	}

	private static PaginationInfo calculatePaginationInfo(
			long total,
			Pageable pageable
	) {
		Objects.requireNonNull(pageable, "pageable must not be null");
		int pageSize = pageable.getPageSize() < 1
				? DEFAULT_PAGE_SIZE
				: pageable.getPageSize();
		int page = Math.max(pageable.getPageNumber(), 0) + FIRST_PAGE;
		return calculatePaginationInfo(
				total,
				page,
				pageSize,
				SortUtils.fromPageable(pageable)
		);
	}

	private static PaginationInfo calculatePaginationInfo(
			long total,
			int page,
			int pageSize,
			List<String> sorting
	) {
		if (total < 0) {
			throw new IllegalArgumentException("total must not be negative");
		}

		int totalPages = (int) Math.ceil((double) total / pageSize);
		return PaginationInfo.builder()
				.total(total)
				.currentPageCount(itemsOnPage(total, page, pageSize))
				.totalPages(totalPages)
				.page(page)
				.size(pageSize)
				.last(page >= totalPages)
				.first(page <= FIRST_PAGE)
				.empty(total == 0)
				.sorting(sorting)
				.build();
	}

	private static long itemsOnPage(long total, int page, int pageSize) {
		if (total == 0) {
			return 0;
		}
		long remaining = total - (long) (page - FIRST_PAGE) * pageSize;
		return Math.max(0, Math.min(remaining, pageSize));
	}
}
