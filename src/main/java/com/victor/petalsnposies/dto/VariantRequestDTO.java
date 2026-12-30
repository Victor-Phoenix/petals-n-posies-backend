package com.victor.petalsnposies.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VariantRequestDTO {

	@NotBlank(message = "Variant type must be selected")
	private String type;
	@NotNull(message = "Price is required")
	@DecimalMin(value = "0.00", message = "Price cannot be negative")
	@DecimalMax(value = "9999.00", message = "Price is too high")
	private BigDecimal price;

	@NotBlank(message = "Description is required")
	private String description;

	@NotBlank(message = "Image URL is required")
	private String imageUrl;
}
