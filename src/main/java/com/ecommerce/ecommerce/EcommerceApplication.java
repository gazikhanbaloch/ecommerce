package com.ecommerce.ecommerce;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

@SpringBootApplication
public class EcommerceApplication {
	public static void main(String[] args) {
		SpringApplication.run(EcommerceApplication.class, args);
	}
}

@Entity
class Product {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String name;
	private double price;
	private int quantity;
	private boolean sold = false;
	private boolean available = true;

	public Long getId()                   { return id; }
	public void setId(Long id)            { this.id = id; }
	public String getName()               { return name; }
	public void setName(String name)      { this.name = name; }
	public double getPrice()              { return price; }
	public void setPrice(double price)    { this.price = price; }
	public int getQuantity()              { return quantity; }
	public void setQuantity(int q)        { this.quantity = q; }
	public boolean isSold()               { return sold; }
	public void setSold(boolean sold)     { this.sold = sold; }
	public boolean isAvailable()          { return available; }
	public void setAvailable(boolean a)   { this.available = a; }
}

interface ProductRepository extends JpaRepository<Product, Long> {
	List<Product> findByNameContainingIgnoreCase(String name);
}

@Service
class ProductService {
	@Autowired
	private ProductRepository repo;

	public List<Product> getAll()            { return repo.findAll(); }
	public Product save(Product p)           { return repo.save(p); }
	public void delete(Long id)              { repo.deleteById(id); }
	public List<Product> search(String name) { return repo.findByNameContainingIgnoreCase(name); }

	public Product update(Long id, Product updated) {
		Product p = repo.findById(id).orElseThrow();
		p.setName(updated.getName());
		p.setPrice(updated.getPrice());
		p.setQuantity(updated.getQuantity());
		p.setSold(updated.isSold());
		p.setAvailable(updated.isAvailable());
		return repo.save(p);
	}
}

@RestController
@CrossOrigin(origins = "http://localhost:3000")
@RequestMapping("/products")
class ProductController {
	@Autowired
	private ProductService service;

	@GetMapping
	public List<Product> getAll() { return service.getAll(); }

	@PostMapping
	public Product add(@RequestBody Product p) { return service.save(p); }

	@DeleteMapping("/{id}")
	public void delete(@PathVariable Long id) { service.delete(id); }

	@PutMapping("/{id}")
	public Product update(@PathVariable Long id, @RequestBody Product p) {
		return service.update(id, p);
	}

	@GetMapping("/search")
	public List<Product> search(@RequestParam String name) {
		return service.search(name);
	}
}