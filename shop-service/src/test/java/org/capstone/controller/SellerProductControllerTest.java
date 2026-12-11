package org.capstone.controller;

import client.CatalogClient;
import client.CatalogProductResponse;
import org.capstone.controller.seller.SellerProductController;
import org.capstone.security.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SellerProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class SellerProductControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean CatalogClient catalogClient;
    @MockitoBean AuthenticationService authenticationService;

    @Test
    void getSellerProducts_ReturnsProducts() throws Exception {
        when(authenticationService.getSellerIdFromAuthenticationContext()).thenReturn(7L);
        when(catalogClient.getProductsBySeller(7L)).thenReturn(List.of(
                new CatalogProductResponse(
                        12L, "Strawberries", null, null, null, null, null, 7L, List.of())));

        mockMvc.perform(get("/api/v1/seller"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].title").value("Strawberries"));
    }
}
