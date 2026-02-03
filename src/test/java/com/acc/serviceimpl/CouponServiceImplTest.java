package com.acc.serviceimpl;

import com.acc.dto.CouponResult;
import com.acc.entity.Coupon;
import com.acc.repository.CouponRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Coupon Service Unit Tests")
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private Coupon validCoupon;

    @BeforeEach
    void setUp() {
        validCoupon = new Coupon();
        validCoupon.setId(1L);
        validCoupon.setCode("SAVE20");
        validCoupon.setDiscountType("PERCENTAGE");
        validCoupon.setDiscountValue(20.0);
        validCoupon.setMinCartValue(500.0);
        validCoupon.setActive(true);
        validCoupon.setUsageLimit(10);
        validCoupon.setTimesUsed(0);
        validCoupon.setStartDate(LocalDateTime.now().minusDays(1));
        validCoupon.setEndDate(LocalDateTime.now().plusDays(1));
    }

    @Nested
    @DisplayName("Validation Logic Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should successfully apply percentage coupon")
        void validateAndApplyCoupon_Percentage_Success() {
            when(couponRepository.findByCode("SAVE20")).thenReturn(Optional.of(validCoupon));

            CouponResult result = couponService.validateAndApplyCoupon("SAVE20", 1000.0);

            assertThat(result.getMessage()).isEqualTo("Coupon applied successfully.");
            assertThat(result.getDiscountAmount()).isEqualTo(200.0); // 20% of 1000
            assertThat(validCoupon.getTimesUsed()).isEqualTo(1);
            verify(couponRepository).save(validCoupon);
        }

        @Test
        @DisplayName("Should apply fixed amount coupon")
        void validateAndApplyCoupon_FixedAmount_Success() {
            validCoupon.setDiscountType("FIXED_AMOUNT");
            validCoupon.setDiscountValue(50.0);
            when(couponRepository.findByCode("FIXED50")).thenReturn(Optional.of(validCoupon));

            CouponResult result = couponService.validateAndApplyCoupon("FIXED50", 1000.0);

            assertThat(result.getDiscountAmount()).isEqualTo(50.0);
        }

        @Test
        @DisplayName("Should fail when cart total is below minimum value")
        void validateAndApplyCoupon_MinCartValueNotMet() {
            when(couponRepository.findByCode("SAVE20")).thenReturn(Optional.of(validCoupon));

            CouponResult result = couponService.validateAndApplyCoupon("SAVE20", 100.0);

            assertThat(result.getMessage()).isEqualTo("Minimum cart value not met.");
            assertThat(result.getDiscountAmount()).isZero();
        }

        @Test
        @DisplayName("Should fail when coupon is expired")
        void validateAndApplyCoupon_Expired() {
            validCoupon.setEndDate(LocalDateTime.now().minusHours(1));
            when(couponRepository.findByCode("SAVE20")).thenReturn(Optional.of(validCoupon));

            CouponResult result = couponService.validateAndApplyCoupon("SAVE20", 1000.0);

            assertThat(result.getMessage()).isEqualTo("Coupon has expired or is not yet valid.");
        }

        @Test
        @DisplayName("Should fail when usage limit is reached")
        void validateAndApplyCoupon_UsageLimitReached() {
            validCoupon.setUsageLimit(5);
            validCoupon.setTimesUsed(5);
            when(couponRepository.findByCode("SAVE20")).thenReturn(Optional.of(validCoupon));

            CouponResult result = couponService.validateAndApplyCoupon("SAVE20", 1000.0);

            assertThat(result.getMessage()).isEqualTo("Coupon usage limit reached.");
        }
    }

    @Nested
    @DisplayName("CRUD Operations")
    class CrudTests {

        @Test
        @DisplayName("Should save coupon if code is unique")
        void createCoupon_Success() {
            when(couponRepository.existsByCodeIgnoreCase("SAVE20")).thenReturn(false);
            when(couponRepository.save(any(Coupon.class))).thenReturn(validCoupon);

            Coupon result = couponService.createCoupon(validCoupon);

            assertThat(result).isNotNull();
            verify(couponRepository).save(validCoupon);
        }
    }
}