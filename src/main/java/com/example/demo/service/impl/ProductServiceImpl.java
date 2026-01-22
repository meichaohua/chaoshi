package com.example.demo.service.impl;

import com.example.demo.dto.ProductDto;
import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.ProductRepository;
import com.example.demo.service.ProductService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Page<ProductDto> getAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return products.map(product -> convertToDto(product));
    }

    @Override
    public ProductDto getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        return convertToDto(product);
    }

    @Override
    public ProductDto createProduct(ProductDto productDto) {
        if (productDto.getBarcode() != null && productRepository.existsByBarcode(productDto.getBarcode())) {
            throw new RuntimeException("Product with barcode " + productDto.getBarcode() + " already exists");
        }
        
        Product product = convertToEntity(productDto);
        Product savedProduct = productRepository.save(product);
        return convertToDto(savedProduct);
    }

    @Override
    public ProductDto updateProduct(Long id, ProductDto productDto) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // 检查条码是否与其他产品冲突
        if (productDto.getBarcode() != null && !productDto.getBarcode().equals(existingProduct.getBarcode()) &&
            productRepository.existsByBarcode(productDto.getBarcode())) {
            throw new RuntimeException("Product with barcode " + productDto.getBarcode() + " already exists");
        }

        // 更新产品信息
        existingProduct.setName(productDto.getName());
        existingProduct.setBarcode(productDto.getBarcode());
        existingProduct.setDescription(productDto.getDescription());
        existingProduct.setPrice(productDto.getPrice());
        existingProduct.setStockQuantity(productDto.getStockQuantity());
        existingProduct.setSafeStock(productDto.getSafeStock());
        existingProduct.setBrand(productDto.getBrand());
        existingProduct.setStatus(productDto.getStatus());

        // 更新分类
        if (productDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            existingProduct.setCategory(category);
        }

        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDto(updatedProduct);
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found with id: " + id);
        }
        productRepository.deleteById(id);
    }

    @Override
    public Page<ProductDto> searchProducts(String keyword, Pageable pageable) {
        Page<Product> products = productRepository.findByKeyword(keyword, pageable);
        return products.map(this::convertToDto);
    }

    @Override
    public Page<ProductDto> getLowStockProducts(Pageable pageable) {
        Page<Product> products = productRepository.findLowStockProducts(pageable);
        return products.map(this::convertToDto);
    }

    private ProductDto convertToDto(Product product) {
        ProductDto dto = modelMapper.map(product, ProductDto.class);
        
        // 设置分类信息
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getId());
            dto.setCategoryName(product.getCategory().getName());
            
            // 构建分类路径
            StringBuilder categoryPath = new StringBuilder();
            Category currentCategory = product.getCategory();
            while (currentCategory != null) {
                if (categoryPath.length() > 0) {
                    categoryPath.insert(0, " > ");
                }
                categoryPath.insert(0, currentCategory.getName());
                currentCategory = categoryRepository.findById(currentCategory.getParentId()).orElse(null);
            }
            dto.setCategoryPath(categoryPath.toString());
        }
        
        return dto;
    }

    private Product convertToEntity(ProductDto productDto) {
        Product product = modelMapper.map(productDto, Product.class);
        
        // 设置分类
        if (productDto.getCategoryId() != null) {
            Category category = categoryRepository.findById(productDto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            product.setCategory(category);
        }
        
        return product;
    }
}