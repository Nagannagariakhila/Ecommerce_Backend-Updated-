package com.acc.serviceimpl;

import com.acc.dto.AddItemToCartRequestDTO;
import com.acc.dto.CartDTO;
import com.acc.entity.Cart;
import com.acc.entity.CartItem;
import com.acc.entity.Customer;
import com.acc.entity.Product;
import com.acc.repository.CartItemRepository;
import com.acc.repository.CartRepository;
import com.acc.repository.CustomerRepository;
import com.acc.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Cart Service Unit Tests")
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;
    @Mock
    private CartItemRepository cartItemRepository;
    @Mock
    private CustomerRepository customerRepository;
    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private CartServiceImpl cartService;

    private Customer customer;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        customer = new Customer();
        customer.setId(1L);

        product = new Product();
        product.setId(101L);
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(100.0));
        product.setStockQuantity(10);
        product.setActive(true);
        product.setDiscountPercentage(10.0);

        cart = new Cart();
        cart.setId(501L);
        cart.setCustomer(customer);
        cart.setCartItems(new ArrayList<>());
        cart.setTotalAmount(BigDecimal.ZERO);

        // SONAR FIX: Global lenient mock to prevent NPE during refreshAndSaveCart
        lenient().when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Nested
    @DisplayName("Add to Cart Operations")
    class AddToCartTests {

        @Test
        @DisplayName("Should add a new product to cart successfully")
        void addProductToCart_NewItem_Success() {
            final AddItemToCartRequestDTO request = new AddItemToCartRequestDTO();
            request.setProductId(101L);
            request.setQuantity(2);

            when(cartRepository.findByCustomer_Id(1L)).thenReturn(Optional.of(cart));
            when(productRepository.findById(101L)).thenReturn(Optional.of(product));
            when(cartItemRepository.findByCartAndProduct(any(), any())).thenReturn(Optional.empty());

            final CartDTO result = cartService.addProductToCart(1L, request);

            assertThat(result).isNotNull();
            assertThat(product.getStockQuantity()).isEqualTo(8);
            verify(cartItemRepository).save(any(CartItem.class));
            verify(productRepository).save(product);
        }

        @Test
        @DisplayName("Should throw exception when stock is insufficient")
        void addProductToCart_InsufficientStock() {
            final AddItemToCartRequestDTO request = new AddItemToCartRequestDTO();
            request.setProductId(101L);
            request.setQuantity(15);

            when(cartRepository.findByCustomer_Id(1L)).thenReturn(Optional.of(cart));
            when(productRepository.findById(101L)).thenReturn(Optional.of(product));

            assertThatThrownBy(() -> cartService.addProductToCart(1L, request))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Not enough stock");
        }
    }

    @Nested
    @DisplayName("Update and Remove Operations")
    class UpdateRemoveTests {

        @Test
        @DisplayName("Should update quantity and adjust stock correctly")
        void updateProductQuantity_Increase_Success() {
            final CartItem existingItem = createCartItem(2);
            cart.getCartItems().add(existingItem);

            when(cartRepository.findByCustomer_Id(1L)).thenReturn(Optional.of(cart));
            when(productRepository.findById(101L)).thenReturn(Optional.of(product));
            when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.of(existingItem));

            cartService.updateProductQuantityInCart(1L, 101L, 5);

            assertThat(product.getStockQuantity()).isEqualTo(7);
            assertThat(existingItem.getQuantity()).isEqualTo(5);
        }

        @Test
        @DisplayName("Should remove product when quantity is set to zero")
        void updateProductQuantity_SetToZero_RemovesItem() {
            final CartItem existingItem = createCartItem(2);
            cart.getCartItems().add(existingItem);

            when(cartRepository.findByCustomer_Id(1L)).thenReturn(Optional.of(cart));
            when(productRepository.findById(101L)).thenReturn(Optional.of(product));
            when(cartItemRepository.findByCartAndProduct(cart, product)).thenReturn(Optional.of(existingItem));

            cartService.updateProductQuantityInCart(1L, 101L, 0);

            assertThat(product.getStockQuantity()).isEqualTo(12);
            verify(cartItemRepository).delete(existingItem);
        }
    }

    private CartItem createCartItem(int quantity) {
        CartItem item = new CartItem();
        item.setCart(cart);
        item.setProduct(product);
        item.setQuantity(quantity);
        item.setPrice(product.getPrice());
        return item;
    }
}