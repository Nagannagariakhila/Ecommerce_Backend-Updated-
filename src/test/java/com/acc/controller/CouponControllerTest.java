package com.acc.controller;

import com.acc.config.GlobalExceptionHandler;
import com.acc.config.JwtUtil;
import com.acc.dto.CouponDto;
import com.acc.dto.CouponResult;
import com.acc.dto.CouponValidation;
import com.acc.entity.Coupon;
import com.acc.service.CouponService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CouponController.class)
@Import(GlobalExceptionHandler.class)
class CouponControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CouponService couponService;

    @MockBean
    private JwtUtil jwtUtil; // Prevents context load failure due to JwtFilter dependency

    @Autowired
    private ObjectMapper objectMapper;

    private Coupon coupon;
    private CouponDto couponDto;
    private static final String TEST_CODE = "SAVE10";
    private static final Long TEST_ID = 1L;

    @BeforeEach
    void setUp() {
        coupon = new Coupon();
        coupon.setId(TEST_ID);
        coupon.setCode(TEST_CODE);
        coupon.setDiscountValue(10.0);

        couponDto = new CouponDto();
        couponDto.setId(TEST_ID);
        couponDto.setCode(TEST_CODE);
        couponDto.setDiscountValue(10.0);
    }

    @Test
    @DisplayName("GET /api/coupons - Success")
    @WithMockUser
    void getAllCoupons_Success() throws Exception {
        when(couponService.getAllCoupons()).thenReturn(Collections.singletonList(coupon));

        mockMvc.perform(get("/api/coupons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").value(TEST_CODE));

        verify(couponService, times(1)).getAllCoupons();
    }

    @Test
    @DisplayName("POST /api/coupons/validate - Success")
    @WithMockUser
    void validateCoupon_Success() throws Exception {
        // Fix: Use setters to avoid "constructor not found" error
        CouponValidation request = new CouponValidation();
        request.setCouponCode(TEST_CODE);
        request.setCartTotal(100.0);

        // Ensure result is instantiated without matchers
        CouponResult result = new CouponResult();
        result.setMessage("Coupon applied");
        result.setDiscountAmount(10.0);
        result.setCouponCode(TEST_CODE);

        when(couponService.validateAndApplyCoupon(eq(TEST_CODE), anyDouble())).thenReturn(result);

        mockMvc.perform(post("/api/coupons/validate")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Coupon applied"));
    }

    @Test
    @DisplayName("POST /api/coupons - Success (200)")
    @WithMockUser
    void createCoupon_Success() throws Exception {
        when(couponService.createCoupon(any(Coupon.class))).thenReturn(coupon);

        mockMvc.perform(post("/api/coupons")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TEST_CODE));
    }

    @Test
    @DisplayName("POST /api/coupons - Conflict (409)")
    @WithMockUser
    void createCoupon_Conflict() throws Exception {
        when(couponService.createCoupon(any(Coupon.class)))
                .thenThrow(new IllegalArgumentException("Coupon already exists"));

        mockMvc.perform(post("/api/coupons")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponDto)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Coupon already exists"));
    }

    @Test
    @DisplayName("PUT /api/coupons/{id} - Success")
    @WithMockUser
    void updateCoupon_Success() throws Exception {
        when(couponService.updateCoupon(eq(TEST_ID), any(Coupon.class))).thenReturn(coupon);

        mockMvc.perform(put("/api/coupons/{id}", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TEST_CODE));
    }

    @Test
    @DisplayName("PUT /api/coupons/{id} - Not Found (404)")
    @WithMockUser
    void updateCoupon_NotFound() throws Exception {
        when(couponService.updateCoupon(eq(TEST_ID), any(Coupon.class)))
                .thenThrow(new RuntimeException("Not Found"));

        mockMvc.perform(put("/api/coupons/{id}", TEST_ID)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(couponDto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/coupons/{id} - Success (204)")
    @WithMockUser
    void deleteCoupon_Success() throws Exception {
        doNothing().when(couponService).deleteCoupon(TEST_ID);

        mockMvc.perform(delete("/api/coupons/{id}", TEST_ID).with(csrf()))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/coupons/code/{code} - Success")
    @WithMockUser
    void getCouponByCode_Success() throws Exception {
        when(couponService.getCouponByCode(TEST_CODE)).thenReturn(Optional.of(coupon));

        mockMvc.perform(get("/api/coupons/code/{code}", TEST_CODE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(TEST_CODE));
    }

    @Test
    @DisplayName("POST /api/coupons/apply - Bad Request (400) on validation error")
    @WithMockUser
    void applyCoupon_Failure() throws Exception {
        CouponValidation request = new CouponValidation();
        request.setCouponCode(TEST_CODE);
        request.setCartTotal(50.0);

        when(couponService.validateAndApplyCoupon(anyString(), anyDouble()))
                .thenThrow(new IllegalArgumentException("Min value not met"));

        mockMvc.perform(post("/api/coupons/apply")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Min value not met"));
    }
}