package dev.suprim.kit.web.response;

import lombok.Builder;

/**
 * Represents a validation error for a specific field.
 */
@Builder
public record ValidationError(
		String field,
		String message
) {}
