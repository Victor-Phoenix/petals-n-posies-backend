package com.victor.petalsnposies.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.victor.petalsnposies.dto.FlowerRequestDTO;
import com.victor.petalsnposies.dto.FlowerResponseDTO;
import com.victor.petalsnposies.model.Flower;
import com.victor.petalsnposies.repository.FlowerRepository;
import com.victor.petalsnposies.service.FlowerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/flower")
public class FlowerController {

	private final FlowerService flowerService;
	private final FlowerRepository flowerRepo;

	public FlowerController(FlowerService flowerService, FlowerRepository flowerRepo) {
		this.flowerService = flowerService;
		this.flowerRepo = flowerRepo;
	}

	@PostMapping("/addFlower")
	public ResponseEntity<Flower> addFlower(@Valid @RequestBody FlowerRequestDTO flower) {
		Flower saved = flowerService.saveFlower(flower);
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@PostMapping("/addAllFlowers")
	public ResponseEntity<List<Flower>> addAllFlowers(@Valid @RequestBody List<FlowerRequestDTO> flowers) {
		List<Flower> saved = flowerService.saveListFlower(flowers);
		return ResponseEntity.status(HttpStatus.CREATED).body(saved);
	}

	@GetMapping("/getAll")
	public ResponseEntity<List<FlowerResponseDTO>> getAllFlower() {
		return ResponseEntity.ok(flowerService.getAllFlower());
	}

	@GetMapping("/{id}")
	public ResponseEntity<FlowerResponseDTO> getFlowerById(@PathVariable Long id) {
		return ResponseEntity.ok(flowerService.getById(id));
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> deleteById(@PathVariable Long id) {
		if (!flowerRepo.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Flower not found");
		}

		flowerService.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping()
	public ResponseEntity<Void> deleteAll() {
		flowerService.deleteAll();
		return ResponseEntity.noContent().build();
	}

	@PutMapping("/update")
	public ResponseEntity<Void> updateFlower(@Valid @RequestBody FlowerRequestDTO flower) {
		flowerService.updateFlower(flower);
		return ResponseEntity.noContent().build();
	}
}	
