package com.victor.petalsnposies.dto;

import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowerRequestDTO {
	private Long id;
    private String name;

    private String sku;
    private Set<String> categories;
    private List<VariantRequestDTO> variants;
}
	