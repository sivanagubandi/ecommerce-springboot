package com.jtspringproject.JtSpringProject.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.jtspringproject.JtSpringProject.dao.categoryDao;
import com.jtspringproject.JtSpringProject.models.Category;

@Service
public class categoryService {
	private final categoryDao categoryDao;

	public categoryService(categoryDao categoryDao) {
		this.categoryDao = categoryDao;
	}

	public Category addCategory(String name) {
		return this.categoryDao.addCategory(validateName(name));
	}

	public List<Category> getCategories() {
		return this.categoryDao.getCategories();
	}

	public Boolean deleteCategory(int id) {
		return this.categoryDao.deleteCategory(id);
	}

	public Category updateCategory(int id, String name) {
		Category updated = this.categoryDao.updateCategory(id, validateName(name));
		if (updated == null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND, "Category not found");
		return updated;
	}

	private String validateName(String name) {
		if (name == null || name.trim().isEmpty() || name.trim().length() > 255) {
			throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, "Invalid category name");
		}
		return name.trim();
	}

	public Category getCategory(int id) {
		return this.categoryDao.getCategory(id);
	}
}
