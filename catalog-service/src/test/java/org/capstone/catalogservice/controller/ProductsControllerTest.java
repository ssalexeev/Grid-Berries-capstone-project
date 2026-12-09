package org.capstone.catalogservice.controller;

import org.capstone.catalogservice.controller.product.ProductsController;
import org.capstone.catalogservice.domain.Product;
import org.capstone.catalogservice.dto.response.ProductResponse;
import org.capstone.catalogservice.service.ProductService;
import org.capstone.catalogservice.util.mapper.product.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.SliceImpl;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductsController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductsControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ProductMapper productMapper;

    @Test
    void getProductsReturnsCatalogSlice() throws Exception {
        ProductResponse product = ProductResponse.builder().id(1L).title("Strawberries").build();
        Slice<ProductResponse> slice = new SliceImpl<>(List.of(product), PageRequest.of(0, 15), false);
        when(productService.getProductsSlice(any(), any())).thenReturn(slice);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].title").value("Strawberries"));
    }

    @Test
    void getProductReturnsMappedProduct() throws Exception {
        Product entity = Product.builder().id(12L).title("Strawberries").build();
        ProductResponse product = ProductResponse.builder().id(12L).title("Strawberries").build();
        when(productService.getProductById(12L)).thenReturn(entity);
        when(productMapper.toResponse(entity)).thenReturn(product);

        mockMvc.perform(get("/api/v1/products/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.title").value("Strawberries"));
    }
}
