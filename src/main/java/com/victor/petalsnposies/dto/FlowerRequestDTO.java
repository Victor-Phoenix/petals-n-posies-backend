package com.victor.petalsnposies.dto;

import java.util.List;
import java.util.Set;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowerRequestDTO {
	private Long id;
	@NotBlank(message = "Name is required")
    private String name;

	@NotBlank(message = "SKU is required")
    private String sku;
    private Set<String> categories;
    @NotEmpty(message = "At least one variant is required")
    @Valid	
    private List<@NotNull @Valid VariantRequestDTO> variants;
}
	