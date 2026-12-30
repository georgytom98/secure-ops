package com.gio.secureops.product;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public ProductService(
        ProductRepository productRepository,
        CategoryRepository categoryRepository,
        ProductMapper productMapper
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.productMapper = productMapper;
    }
    
    
    @Transactional(readOnly = true)
    public ProductPage findPage(ProductSearchCriteria criteria, int page, int size, String sort) {
        size = normalizeSize(size);

        Sort sortObject = buildSort(sort);
        Pageable pageable = PageRequest.of(page, size, sortObject);

        Specification<Product> spec = buildSpecification(criteria);
        Page<Product> resultPage = productRepository.findAll(spec, pageable);

        return new ProductPage(
            resultPage.getContent(),
            resultPage.getNumber(),
            resultPage.getSize(),
            (int) resultPage.getTotalElements(),
            resultPage.getTotalPages(),
            resultPage.hasNext(),
            resultPage.hasPrevious()
        );
    }

    @Transactional(readOnly = true)
    public ProductPageResponse findPageResponse(ProductSearchCriteria criteria, int page, int size, String sort) {
        
        ProductPage resultPage = findPage(criteria, page, size, sort);

        List<ProductResponse> responseItems = resultPage.items()
            .stream()
            .map(productMapper::toResponse)
            .toList();
        
        return new ProductPageResponse(
            responseItems,
            resultPage.page(),
            resultPage.size(),
            resultPage.totalItems(),
            resultPage.totalPages(),
            resultPage.hasNext(),
            resultPage.hasPrevious()
        );
    }

    @Transactional(readOnly = true)
    public ProductResponse getResponseById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        return productMapper.toResponse(product);
    }


    private Specification<Product> buildSpecification(ProductSearchCriteria criteria) {
        return Specification
            .where(ProductSpecifications.nameContains(criteria.name()))
            .and(ProductSpecifications.priceLessThanOrEqual(criteria.maxPrice()))
            .and(ProductSpecifications.priceGreaterThanOrEqual(criteria.minPrice()))
            .and(ProductSpecifications.stockLessThanOrEqual(criteria.maxStock()))
            .and(ProductSpecifications.stockGreaterThanOrEqual(criteria.minStock()));
    }

    @Transactional(readOnly = true)
    public List<Product> findAll(ProductSearchCriteria criteria) {
        Specification<Product> spec = buildSpecification(criteria);
        return productRepository.findAll(spec);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));

        Product product = new Product(
            request.name(),
            request.price(),
            request.stockQuantity()
        );
        product.changeCategory(category);

        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        Category category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));
        
        product.update(request.name(), request.price(), request.stockQuantity());
        product.changeCategory(category);

        return productMapper.toResponse(product);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ProductResponse patch(Long id, PatchProductRequest request) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new CategoryNotFoundException(request.categoryId()));
            product.changeCategory(category);
        }

        if (request.name() != null) {
            product.changeName(request.name());
        }

        if (request.price() != null) {
            product.changePrice(request.price());
        }

        if (request.stockQuantity() != null) {
            product.changeStockQuantity(request.stockQuantity());
        }

        return productMapper.toResponse(product);
    }
    
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public void deleteById(Long id) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        productRepository.delete(product);
    }

    private Sort buildSort(String sort) {
        if (sort == null || sort.isBlank())
            return Sort.by(Sort.Direction.DESC, "id");

        String[] parts = sort.split(",");
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim().toLowerCase();
        }

        List<String> allowedParts = List.of("id", "price", "stock"); 

        String lastPart = parts[parts.length -1];
        int offset = 
            (lastPart.equals("asc") || lastPart.equals("desc")) ? 1 : 0;

        Sort.Direction direction = lastPart.equals("asc") ? 
            Sort.Direction.ASC : 
            Sort.Direction.DESC;

        List<Sort.Order> order = new ArrayList<>();

        for(int i = 0; i < parts.length - offset; i++) {
            if (allowedParts.contains(parts[i])) {
                order.add(new Sort.Order(direction, parts[i]));
            }
            if (order.size() == 3) break;
        }
        
        if (order.isEmpty()) {
            return Sort.by(Sort.Direction.DESC, "id");
        }

        return Sort.by(order);
    }

    private int normalizeSize(int size) {
        if (size <= 0)
            return 10;
        return Math.min(size, 25);
    }
}
