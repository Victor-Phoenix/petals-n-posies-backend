package com.victor.petalsnposies.dto;

import java.util.List;
import java.util.Set;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowerResponseDTO {

	private Long id;
    private String name;

    private Set<String> categories;
    private List<VariantResponseDTO> variants;
}
