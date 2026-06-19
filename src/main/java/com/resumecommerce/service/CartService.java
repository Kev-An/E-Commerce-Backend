package com.resumecommerce.service;

import com.resumecommerce.domain.Cart;
import com.resumecommerce.domain.CartItem;
import com.resumecommerce.domain.Product;
import com.resumecommerce.domain.User;
import com.resumecommerce.dto.CartDtos.AddCartItemRequest;
import com.resumecommerce.dto.CartDtos.CartItemResponse;
import com.resumecommerce.dto.CartDtos.CartResponse;
import com.resumecommerce.exception.ConflictException;
import com.resumecommerce.exception.NotFoundException;
import com.resumecommerce.repository.CartRepository;
import com.resumecommerce.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;

    public CartService(CartRepository cartRepository, ProductRepository productRepository, CurrentUserService currentUserService) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public CartResponse getMyCart() {
        return toResponse(getOrCreateCart(currentUserService.currentUser()));
    }

    @Transactional
    public CartResponse addItem(AddCartItemRequest request) {
        User user = currentUserService.currentUser();
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new NotFoundException("Product not found."));
        if (product.getStockQuantity() < request.quantity()) {
            throw new ConflictException("Requested quantity exceeds available stock.");
        }

        Cart cart = getOrCreateCart(user);
        cart.addItem(product, request.quantity());
        return toResponse(cartRepository.save(cart));
    }

    @Transactional
    public void clearMyCart() {
        Cart cart = getOrCreateCart(currentUserService.currentUser());
        cart.clear();
        cartRepository.save(cart);
    }

    Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> cartRepository.save(new Cart(user)));
    }

    private CartResponse toResponse(Cart cart) {
        return new CartResponse(
                cart.getItems().stream().map(this::toItemResponse).toList(),
                cart.total()
        );
    }

    private CartItemResponse toItemResponse(CartItem item) {
        Product product = item.getProduct();
        return new CartItemResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                item.getQuantity(),
                item.lineTotal()
        );
    }
}
