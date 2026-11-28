package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestController {

	private final CustomerRepository repository;

	public CustomerRestController(CustomerRepository repository) {
		this.repository = repository;
	}

	// GET /api/customers and GET /api/customers?name=John
	@GetMapping
	public ResponseEntity<List<Customer>> getAllCustomers(
			@RequestParam(required = false) String name) {
		if (StringUtils.hasText(name)) {
			List<Customer> filtered = repository
					.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(name, name);
			return ResponseEntity.ok(filtered);
		}
		return ResponseEntity.ok(repository.findAll());
	}

	// GET /api/customers/{id}
	@GetMapping("/{id}")
	public ResponseEntity<?> getCustomerById(@PathVariable Long id) {
		return repository.findById(id)
				.<ResponseEntity<?>>map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("error", "Customer not found with id: " + id)));
	}

	// POST /api/customers
	@PostMapping
	public ResponseEntity<?> createCustomer(@RequestBody Customer request) {
		if (!isValidCustomer(request)) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", "Both firstName and lastName are required."));
		}

		Customer saved = repository.save(new Customer(
				request.getFirstName().trim(),
				request.getLastName().trim()));

		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.getId())
				.toUri();

		return ResponseEntity.created(location).body(saved);
	}

	// PUT /api/customers/{id}
	@PutMapping("/{id}")
	public ResponseEntity<?> updateCustomer(@PathVariable Long id, @RequestBody Customer request) {
		if (!isValidCustomer(request)) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", "Both firstName and lastName are required."));
		}

		return repository.findById(id)
				.<ResponseEntity<?>>map(existing -> {
					existing.setFirstName(request.getFirstName().trim());
					existing.setLastName(request.getLastName().trim());
					return ResponseEntity.ok(repository.save(existing));
				})
				.orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
						.body(Map.of("error", "Customer not found with id: " + id)));
	}

	// DELETE /api/customers/{id}
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteCustomer(@PathVariable Long id) {
		if (!repository.existsById(id)) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(Map.of("error", "Customer not found with id: " + id));
		}
		repository.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	private boolean isValidCustomer(Customer customer) {
		return customer != null
				&& StringUtils.hasText(customer.getFirstName())
				&& StringUtils.hasText(customer.getLastName());
	}
}