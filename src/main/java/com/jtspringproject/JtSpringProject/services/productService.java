package com.jtspringproject.JtSpringProject.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jtspringproject.JtSpringProject.dao.productDao;
import com.jtspringproject.JtSpringProject.models.Product;

@Service
public class productService {
	private final productDao productDao;

	public productService(productDao productDao) {
		this.productDao = productDao;
	}

	public List<Product> getProducts() {
		return this.productDao.getProducts();
	}

	public Product addProduct(Product product) {
		return this.productDao.addProduct(product);
	}

	public Product getProduct(int id) {
		return this.productDao.getProduct(id);
	}

	@org.springframework.transaction.annotation.Transactional
	public Product updateProduct(int id, Product product) {
		Product existing = this.productDao.getProduct(id);
		if (existing == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Product not found");
		existing.setName(product.getName());
		existing.setCategory(product.getCategory());
		existing.setDescription(product.getDescription());
		existing.setPrice(product.getPrice());
		existing.setImage(product.getImage());
		existing.setWeight(product.getWeight());
		existing.setQuantity(product.getQuantity());
		return existing;
	}

	public boolean deleteProduct(int id) {
		return this.productDao.deleteProduct(id);
	}
}
