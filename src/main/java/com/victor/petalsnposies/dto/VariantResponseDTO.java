package com.victor.petalsnposies.dto;

import java.math.BigDecimal;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class VariantResponseDTO {
	private String type;
	private BigDecimal price;
	private String description;
	private String imageUrl;
}
