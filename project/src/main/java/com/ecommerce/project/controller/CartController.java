package com.ecommerce.project.controller;

    import com.ecommerce.project.model.Cart;
    import com.ecommerce.project.payload.CartDTO;
    import com.ecommerce.project.repositories.CartRepository;
    import com.ecommerce.project.service.CartService;
    import com.ecommerce.project.util.AuthUtil;
    import com.ecommerce.project.exceptions.ResourceNotFoundException;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.ResponseEntity;
    import org.springframework.web.bind.annotation.*;

    import java.util.List;

    @RestController
    @RequestMapping("/api")
    public class CartController {

        @Autowired
        private CartRepository cartRepository;

        @Autowired
        private AuthUtil authUtil;

        @Autowired
        private CartService cartService;

        @PostMapping("/carts/products/{productId}/quantity/{quantity}")
        public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long productId,
                                                        @PathVariable Integer quantity){
            CartDTO cartDTO = cartService.addProductToCart(productId, quantity);
            return new ResponseEntity<>(cartDTO, HttpStatus.CREATED);
        }

        @GetMapping("/carts")
        public ResponseEntity<List<CartDTO>> getCarts() {
            List<CartDTO> cartDTOs = cartService.getAllCarts();
            // Use 200 OK for successful GET returning a list
            return new ResponseEntity<>(cartDTOs, HttpStatus.OK);
        }

        @GetMapping("/carts/users/cart")
        public ResponseEntity<CartDTO> getCartById(){
            String emailId = authUtil.loggedInEmail();
            Cart cart = cartRepository.findCartByEmail(emailId);
            if (cart == null) {
                // Return 404 when no cart found for logged-in user
                throw new ResourceNotFoundException("Cart", "email", emailId);
                // Alternatively: return ResponseEntity.notFound().build();
            }
            Long cartId = cart.getCartId();
            CartDTO cartDTO = cartService.getCart(emailId, cartId);
            return new ResponseEntity<>(cartDTO, HttpStatus.OK);
        }

        @PutMapping("/cart/products/{productId}/quantity/{operation}")
        public ResponseEntity<CartDTO> updateCartProduct(@PathVariable Long productId,
                                                         @PathVariable String operation) {

            CartDTO cartDTO = cartService.updateProductQuantityInCart(productId,
                    operation.equalsIgnoreCase("delete") ? -1 : 1);

            return new ResponseEntity<>(cartDTO, HttpStatus.OK);
        }

        @DeleteMapping("/carts/{cartId}/product/{productId}")
        public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId,
                                                            @PathVariable Long productId) {
            String status = cartService.deleteProductFromCart(cartId, productId);

            return new ResponseEntity<>(status, HttpStatus.OK);
        }
    }