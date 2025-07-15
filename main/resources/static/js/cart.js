// Cart Management for Outiland Technology

class CartManager {
    constructor() {
        this.cart = this.loadCart();
        this.init();
    }

    init() {
        this.updateCartCount();
        this.bindEvents();

        // Initialize cart display if on cart page
        if (window.location.pathname === '/cart') {
            this.renderCartPage();
        }
    }

    // Load cart from localStorage
    loadCart() {
        try {
            return JSON.parse(localStorage.getItem('outiland_cart') || '[]');
        } catch (e) {
            console.error('Error loading cart:', e);
            return [];
        }
    }

    // Save cart to localStorage
    saveCart() {
        try {
            localStorage.setItem('outiland_cart', JSON.stringify(this.cart));
        } catch (e) {
            console.error('Error saving cart:', e);
        }
    }

    // Add item to cart
    addToCart(productId, quantity = 1) {
        if (isLoading) return;

        showLoading(document.querySelector(`[data-product-id="${productId}"]`));

        // Get product details from API
        fetch(`/api/products/${productId}`)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Product not found');
                }
                return response.json();
            })
            .then(product => {
                const existingItem = this.cart.find(item => item.id === productId);

                if (existingItem) {
                    existingItem.quantity += quantity;
                } else {
                    this.cart.push({
                        id: product.id,
                        name: product.name,
                        price: product.price,
                        quantity: quantity,
                        imageUrl: product.imageUrl,
                        stock: product.stock
                    });
                }

                this.saveCart();
                this.updateCartCount();
                this.updateCartDisplay();

                // Show success notification
                showNotification(`${product.name} ajouté au panier !`, 'success');

                // Show cart toast
                this.showCartToast();
            })
            .catch(error => {
                console.error('Error adding to cart:', error);
                showNotification('Erreur lors de l\'ajout au panier', 'error');
            })
            .finally(() => {
                hideLoading(document.querySelector(`[data-product-id="${productId}"]`),
                    '<i class="fas fa-cart-plus me-1"></i>Ajouter au panier');
            });
    }

    // Remove item from cart
    removeFromCart(productId) {
        this.cart = this.cart.filter(item => item.id !== productId);
        this.saveCart();
        this.updateCartCount();
        this.updateCartDisplay();
        showNotification('Produit retiré du panier', 'info');
    }

    // Update item quantity
    updateQuantity(productId, quantity) {
        const item = this.cart.find(item => item.id === productId);

        if (item) {
            if (quantity <= 0) {
                this.removeFromCart(productId);
            } else if (quantity > item.stock) {
                showNotification(`Stock maximum: ${item.stock}`, 'warning');
                return;
            } else {
                item.quantity = quantity;
                this.saveCart();
                this.updateCartCount();
                this.updateCartDisplay();
            }
        }
    }

    // Update cart count in UI
    updateCartCount() {
        const count = this.getItemCount();
        const countElements = document.querySelectorAll('.cart-count');

        countElements.forEach(el => {
            el.textContent = count;
            el.style.display = count > 0 ? 'inline' : 'none';
        });
    }

    // Get total item count
    getItemCount() {
        return this.cart.reduce((total, item) => total + item.quantity, 0);
    }

    // Get total price
    getTotal() {
        return this.cart.reduce((total, item) => total + (item.price * item.quantity), 0);
    }

    // Show cart toast notification
    showCartToast() {
        const existingToast = document.getElementById('cart-toast');
        if (existingToast) {
            const bsToast = new bootstrap.Toast(existingToast);
            bsToast.show();
        }
    }

    // Bind event listeners
    bindEvents() {
        // Add to cart buttons
        document.addEventListener('click', (e) => {
            if (e.target.matches('.add-to-cart') || e.target.closest('.add-to-cart')) {
                e.preventDefault();
                const button = e.target.matches('.add-to-cart') ? e.target : e.target.closest('.add-to-cart');
                const productId = parseInt(button.dataset.productId);

                if (productId && !button.disabled) {
                    this.addToCart(productId);
                }
            }
        });

        // Cart quantity controls
        document.addEventListener('click', (e) => {
            if (e.target.matches('.cart-qty-btn')) {
                e.preventDefault();
                const productId = parseInt(e.target.dataset.productId);
                const action = e.target.dataset.action;
                const item = this.cart.find(item => item.id === productId);

                if (item) {
                    if (action === 'increase') {
                        this.updateQuantity(productId, item.quantity + 1);
                    } else if (action === 'decrease') {
                        this.updateQuantity(productId, item.quantity - 1);
                    }
                }
            }
        });

        // Remove from cart buttons
        document.addEventListener('click', (e) => {
            if (e.target.matches('.remove-from-cart') || e.target.closest('.remove-from-cart')) {
                e.preventDefault();
                const button = e.target.matches('.remove-from-cart') ? e.target : e.target.closest('.remove-from-cart');
                const productId = parseInt(button.dataset.productId);

                if (productId) {
                    this.removeFromCart(productId);
                }
            }
        });

        // Quantity input change
        document.addEventListener('change', (e) => {
            if (e.target.matches('.cart-qty-input')) {
                const productId = parseInt(e.target.dataset.productId);
                const quantity = parseInt(e.target.value);

                if (productId && quantity >= 0) {
                    this.updateQuantity(productId, quantity);
                }
            }
        });
    }

    // Update cart display (for cart page)
    updateCartDisplay() {
        if (window.location.pathname === '/cart') {
            this.renderCartPage();
        }
    }

    // Render cart page
    renderCartPage() {
        const cartContainer = document.getElementById('cart-items');
        const totalElement = document.getElementById('cart-total');
        const finalTotalElement = document.getElementById('cart-final-total');

        if (!cartContainer) return;

        if (this.cart.length === 0) {
            cartContainer.innerHTML = `
                <div class="text-center py-5">
                    <i class="fas fa-shopping-cart fa-4x text-muted mb-4"></i>
                    <h4 class="text-muted mb-3">Votre panier est vide</h4>
                    <p class="text-muted mb-4">Découvrez nos produits et commencez vos achats</p>
                    <a href="/products" class="btn btn-primary btn-lg">
                        <i class="fas fa-shopping-bag me-2"></i>Continuer mes achats
                    </a>
                </div>
            `;

            if (totalElement) totalElement.textContent = '0 DH';
            if (finalTotalElement) finalTotalElement.textContent = '0 DH';
            return;
        }

        cartContainer.innerHTML = this.cart.map(item => `
            <div class="cart-item border-bottom py-3" data-product-id="${item.id}">
                <div class="row align-items-center">
                    <div class="col-md-2">
                        <img src="${item.imageUrl || '/images/placeholder.jpg'}" 
                             class="img-fluid rounded" 
                             alt="${item.name}"
                             style="width: 80px; height: 80px; object-fit: cover;">
                    </div>
                    <div class="col-md-4">
                        <h6 class="mb-1">${item.name}</h6>
                        <p class="text-muted mb-0">${formatPrice(item.price)}</p>
                        <small class="text-muted">Stock disponible: ${item.stock}</small>
                    </div>
                    <div class="col-md-3">
                        <div class="input-group input-group-sm" style="max-width: 140px;">
                            <button class="btn btn-outline-secondary cart-qty-btn" 
                                    data-product-id="${item.id}" 
                                    data-action="decrease"
                                    ${item.quantity <= 1 ? 'disabled' : ''}>
                                <i class="fas fa-minus"></i>
                            </button>
                            <input type="number" 
                                   class="form-control text-center cart-qty-input" 
                                   value="${item.quantity}" 
                                   min="1" 
                                   max="${item.stock}"
                                   data-product-id="${item.id}">
                            <button class="btn btn-outline-secondary cart-qty-btn" 
                                    data-product-id="${item.id}" 
                                    data-action="increase"
                                    ${item.quantity >= item.stock ? 'disabled' : ''}>
                                <i class="fas fa-plus"></i>
                            </button>
                        </div>
                    </div>
                    <div class="col-md-2">
                        <strong class="text-primary">${formatPrice(item.price * item.quantity)}</strong>
                    </div>
                    <div class="col-md-1">
                        <button class="btn btn-sm btn-outline-danger remove-from-cart" 
                                data-product-id="${item.id}"
                                title="Supprimer">
                            <i class="fas fa-trash"></i>
                        </button>
                    </div>
                </div>
            </div>
        `).join('');

        const total = this.getTotal();
        if (totalElement) totalElement.textContent = formatPrice(total);
        if (finalTotalElement) finalTotalElement.textContent = formatPrice(total);
    }

    // Clear entire cart
    clearCart() {
        this.cart = [];
        this.saveCart();
        this.updateCartCount();
        this.updateCartDisplay();
        showNotification('Panier vidé', 'info');
    }

    // Get cart data for checkout
    getCartData() {
        return {
            items: this.cart,
            total: this.getTotal(),
            itemCount: this.getItemCount()
        };
    }
}

// Initialize cart manager
const cartManager = new CartManager();

// Checkout functionality
function proceedToCheckout() {
    const cartData = cartManager.getCartData();

    if (cartData.itemCount === 0) {
        showNotification('Votre panier est vide', 'warning');
        return;
    }

    // Check if user is logged in
    fetch('/api/auth/check')
        .then(response => {
            if (response.status === 401) {
                // Redirect to login
                showNotification('Veuillez vous connecter pour continuer', 'warning');
                setTimeout(() => {
                    window.location.href = '/login?redirect=' + encodeURIComponent('/checkout');
                }, 1500);
            } else {
                // Proceed to checkout
                window.location.href = '/checkout';
            }
        })
        .catch(error => {
            console.error('Auth check error:', error);
            // Assume not logged in
            window.location.href = '/login?redirect=' + encodeURIComponent('/checkout');
        });
}

// Export for global use
window.cartManager = cartManager;
window.proceedToCheckout = proceedToCheckout;