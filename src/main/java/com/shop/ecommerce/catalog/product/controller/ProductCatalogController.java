package com.shop.ecommerce.catalog.product.controller;

import com.shop.ecommerce.catalog.product.dto.ProductCard;
import com.shop.ecommerce.catalog.product.dto.ProductResponse;
import com.shop.ecommerce.catalog.product.dto.ShopFacets;
import com.shop.ecommerce.catalog.product.service.ProductService;
import com.shop.ecommerce.common.web.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductCatalogController {

    private final ProductService productService;


    // ?category=women&search=&brand=A&brand=B&minPrice=10000&maxPrice=90000&inStock=true&sort=price_asc
    @GetMapping
    public PageResponse<ProductCard> search(@RequestParam(required = false) String category,
                                            @RequestParam(defaultValue = "") String search,
                                            @RequestParam(name = "brand", required = false) List<String> brands,
                                            @RequestParam(required = false) Long minPrice,
                                            @RequestParam(required = false) Long maxPrice,
                                            @RequestParam(defaultValue = "false") boolean inStock,
                                            @RequestParam(defaultValue = "name") String sort,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "24") int size) {
        return productService.findShop(category, search, brands, minPrice, maxPrice, inStock, sort, page, size);
    }

    @GetMapping("/facets")
    public ShopFacets facets(@RequestParam(required = false) String category,
                             @RequestParam(defaultValue = "") String search) {
        return productService.facets(category, search);
    }

    @GetMapping("/{slug}")
    public ProductResponse findBySlug(@PathVariable String slug) {
        return productService.findPublicBySlug(slug);
    }
}
