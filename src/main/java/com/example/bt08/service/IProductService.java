package com.example.bt08.service;

import java.util.List;

import com.example.bt08.entity.Product;
import com.example.bt08.model.ProductRequest;

public interface IProductService {

	List<Product> findAll();

	Product findById(Long id);

	Product create(ProductRequest request);

	Product update(Long id, ProductRequest request);

	void deleteById(Long id);
}
