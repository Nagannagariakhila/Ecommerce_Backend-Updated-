package com.acc.serviceimpl;



import com.acc.dto.AddItemToCartRequestDTO;

import com.acc.dto.CartDTO;

import com.acc.dto.CartItemDTO;

import com.acc.entity.Cart;

import com.acc.entity.CartItem;

import com.acc.entity.Customer;

import com.acc.entity.Product;

import com.acc.exception.ResourceNotFoundException;

import com.acc.repository.CartItemRepository;

import com.acc.repository.CartRepository;

import com.acc.repository.CustomerRepository;

import com.acc.repository.ProductRepository;

import com.acc.service.CartService;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;



import java.math.BigDecimal;

import java.math.RoundingMode;

import java.time.LocalDateTime;

import java.util.ArrayList;

import java.util.List;

import java.util.Optional;



@Service

public class CartServiceImpl implements CartService {



    private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);



    private static final String PRODUCT_RESOURCE = "Product";

    private static final String CUSTOMER_RESOURCE = "Customer";

    private static final String ID_PARAM = "Id";

    private static final String CART_ITEM_RESOURCE = "CartItem";

    private static final int CURRENCY_SCALE = 2;



    private final CartRepository cartRepository;

    private final CartItemRepository cartItemRepository;

    private final CustomerRepository customerRepository;

    private final ProductRepository productRepository;



    public CartServiceImpl(CartRepository cartRepository,

                           CartItemRepository cartItemRepository,

                           CustomerRepository customerRepository,

                           ProductRepository productRepository) {

        this.cartRepository = cartRepository;

        this.cartItemRepository = cartItemRepository;

        this.customerRepository = customerRepository;

        this.productRepository = productRepository;

    }



    private Cart getOrCreateCartEntity(Long customerId) {

        return cartRepository.findByCustomer_Id(customerId)

                .orElseGet(() -> {

                    log.info("Creating new cart for customer ID: {}", customerId);

                    Customer customer = customerRepository.findById(customerId)

                            .orElseThrow(() -> new ResourceNotFoundException(CUSTOMER_RESOURCE, ID_PARAM, customerId));



                    Cart cart = new Cart();

                    cart.setCustomer(customer);

                    cart.setCreatedAt(LocalDateTime.now());

                    cart.setUpdatedAt(LocalDateTime.now());

                    cart.setTotalAmount(BigDecimal.ZERO);

                    cart.setCartItems(new ArrayList<>());

                    return cartRepository.save(cart);

                });

    }



    @Override

    @Transactional

    public CartDTO getOrCreateCart(Long customerId) {

        return convertToDTO(getOrCreateCartEntity(customerId));

    }



    @Override

    @Transactional

    public CartDTO addProductToCart(Long customerId, AddItemToCartRequestDTO addItemToCartDTO) {

        if (addItemToCartDTO.getQuantity() <= 0) {

            throw new IllegalArgumentException("Quantity must be greater than zero.");

        }



        Cart cart = getOrCreateCartEntity(customerId);

        Product product = productRepository.findById(addItemToCartDTO.getProductId())

                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE, ID_PARAM, addItemToCartDTO.getProductId()));



        validateProductPurchase(product, addItemToCartDTO.getQuantity());



        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)

                .orElseGet(() -> createNewCartItem(cart, product));



        cartItem.setQuantity(cartItem.getQuantity() + addItemToCartDTO.getQuantity());

        cartItemRepository.save(cartItem);



        product.setStockQuantity(product.getStockQuantity() - addItemToCartDTO.getQuantity());

        productRepository.save(product);



        return refreshAndSaveCart(cart);

    }



    private void validateProductPurchase(Product product, int quantity) {

        if (!product.isActive()) {

            throw new IllegalArgumentException("Product is not available for purchase.");

        }

        if (product.getStockQuantity() < quantity) {

            throw new IllegalArgumentException("Not enough stock for product: " + product.getName());

        }

    }



    private CartItem createNewCartItem(Cart cart, Product product) {

        CartItem newItem = new CartItem();

        newItem.setCart(cart);

        newItem.setProduct(product);

        newItem.setPrice(product.getPrice());

        newItem.setQuantity(0);

        cart.addCartItem(newItem);

        return newItem;

    }



    @Override

    @Transactional

    public CartDTO updateProductQuantityInCart(Long customerId, Long productId, Integer newQuantity) {

        if (newQuantity < 0) {

            throw new IllegalArgumentException("Quantity cannot be negative.");

        }



        Cart cart = getOrCreateCartEntity(customerId);

        if (newQuantity == 0) {

            return performRemoval(cart, productId);

        }



        Product product = productRepository.findById(productId)

                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE, ID_PARAM, productId));



        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)

                .orElseThrow(() -> new ResourceNotFoundException(CART_ITEM_RESOURCE, "Product Not Found", productId));



        int difference = newQuantity - cartItem.getQuantity();

        if (difference > product.getStockQuantity()) {

            throw new IllegalArgumentException("Insufficient stock. Only " + product.getStockQuantity() + " more available.");

        }



        product.setStockQuantity(product.getStockQuantity() - difference);

        productRepository.save(product);



        cartItem.setQuantity(newQuantity);

        cartItemRepository.save(cartItem);



        return refreshAndSaveCart(cart);

    }



    @Override

    @Transactional

    public CartDTO removeProductFromCart(Long customerId, Long productId) {

        Cart cart = getOrCreateCartEntity(customerId);

        return performRemoval(cart, productId);

    }



    private CartDTO performRemoval(Cart cart, Long productId) {

        Product product = productRepository.findById(productId)

                .orElseThrow(() -> new ResourceNotFoundException(PRODUCT_RESOURCE, ID_PARAM, productId));



        CartItem cartItem = cartItemRepository.findByCartAndProduct(cart, product)

                .orElseThrow(() -> new ResourceNotFoundException(CART_ITEM_RESOURCE, "Product Not Found", productId));



        product.setStockQuantity(product.getStockQuantity() + cartItem.getQuantity());

        productRepository.save(product);



        cart.removeCartItem(cartItem);

        cartItemRepository.delete(cartItem);



        return refreshAndSaveCart(cart);

    }



    @Override

    @Transactional

    public void clearCart(Long customerId) {

        Cart cart = getOrCreateCartEntity(customerId);

        List<CartItem> items = new ArrayList<>(cart.getCartItems());



        for (CartItem item : items) {

            Product product = item.getProduct();

            if (product != null) {

                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());

                productRepository.save(product);

            }

            cart.removeCartItem(item);

            cartItemRepository.delete(item);

        }

        refreshAndSaveCart(cart);

    }



    private CartDTO refreshAndSaveCart(Cart cart) {

        updateCartTotal(cart);

        cart.setUpdatedAt(LocalDateTime.now());

        return convertToDTO(cartRepository.save(cart));

    }



    private void updateCartTotal(Cart cart) {

        BigDecimal total = cart.getCartItems().stream()

                .map(item -> calculateDiscountedPrice(item.getPrice(), item.getProduct().getDiscountPercentage())

                        .multiply(BigDecimal.valueOf(item.getQuantity())))

                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotalAmount(total);

    }



    private BigDecimal calculateDiscountedPrice(BigDecimal originalPrice, Double discountPercent) {

        if (discountPercent == null || discountPercent <= 0.0) {

            return originalPrice.setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);

        }

        BigDecimal discountFactor = BigDecimal.valueOf(discountPercent)

                .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

        BigDecimal discountAmount = originalPrice.multiply(discountFactor);

        return originalPrice.subtract(discountAmount).setScale(CURRENCY_SCALE, RoundingMode.HALF_UP);

    }



    private CartDTO convertToDTO(Cart cart) {

        CartDTO dto = new CartDTO();

        dto.setId(cart.getId());

        dto.setCustomerId(cart.getCustomer().getId());

        dto.setCreatedAt(cart.getCreatedAt());

        dto.setUpdatedAt(cart.getUpdatedAt());

        dto.setTotalAmount(cart.getTotalAmount());

        dto.setCartItems(cart.getCartItems().stream()

                .filter(item -> item.getProduct() != null && item.getProduct().isActive())

                .map(this::convertCartItemToDTO)

                .toList());

        return dto;

    }



    private CartItemDTO convertCartItemToDTO(CartItem cartItem) {

        Product product = cartItem.getProduct();

        CartItemDTO dto = new CartItemDTO();

        dto.setId(cartItem.getId());

        dto.setProductId(product.getId());

        dto.setProductName(product.getName());

        dto.setQuantity(cartItem.getQuantity());

        dto.setPrice(cartItem.getPrice());

        dto.setStockQuantity(product.getStockQuantity());

        dto.setDiscountPercentage(product.getDiscountPercentage());

        dto.setDiscountedPrice(calculateDiscountedPrice(cartItem.getPrice(), product.getDiscountPercentage()));



// SONAR FIX: Map category for "kg" logic (Enum to String)

        Optional.ofNullable(product.getCategory())

                .ifPresent(category -> dto.setCategory(category.name()));



// SONAR FIX: Extract first image safely

        String rawUrls = product.getRawImageUrls();

        if (rawUrls != null && !rawUrls.isBlank()) {

            dto.setImageUrl(rawUrls.split(",")[0].trim());

        } else {

            dto.setImageUrl("assets/images/default-product.png");

        }



        return dto;

    }



    @Override

    @Transactional(readOnly = true)

    public CartDTO getCartById(Long cartId) {

        return cartRepository.findById(cartId)

                .map(this::convertToDTO)

                .orElseThrow(() -> new ResourceNotFoundException("Cart", ID_PARAM, cartId));

    }



    @Override

    @Transactional(readOnly = true)

    public List<CartDTO> getAllCarts() {

        return cartRepository.findAll().stream().map(this::convertToDTO).toList();

    }

}