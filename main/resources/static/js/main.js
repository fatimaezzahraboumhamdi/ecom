// Main JavaScript file for Outiland Technology

// Global variables
let isLoading = false;

// Document ready
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
});

// Initialize application
function initializeApp() {
    initializeTooltips();
    initializeNavigation();
    initializeLazyLoading();
    initializeScrollEffects();
    initializeFormValidation();

    // Initialize cart count
    if (typeof cartManager !== 'undefined') {
        cartManager.updateCartCount();
    }

    console.log('Outiland Technology App initialized');
}

// Initialize Bootstrap tooltips
function initializeTooltips() {
    const tooltipTriggerList = [].slice.call(document.querySelectorAll('[data-bs-toggle="tooltip"]'));
    tooltipTriggerList.map(function (tooltipTriggerEl) {
        return new bootstrap.Tooltip(tooltipTriggerEl);
    });
}

// Initialize navigation effects
function initializeNavigation() {
    // Smooth scrolling for anchor links
    document.querySelectorAll('a[href^="#"]').forEach(anchor => {
        anchor.addEventListener('click', function (e) {
            e.preventDefault();
            const target = document.querySelector(this.getAttribute('href'));
            if (target) {
                target.scrollIntoView({
                    behavior: 'smooth',
                    block: 'start'
                });
            }
        });
    });

    // Navbar background on scroll
    window.addEventListener('scroll', function() {
        const navbar = document.querySelector('.navbar');
        if (navbar) {
            if (window.scrollY > 50) {
                navbar.classList.add('navbar-scrolled');
            } else {
                navbar.classList.remove('navbar-scrolled');
            }
        }
    });
}

// Initialize lazy loading for images
function initializeLazyLoading() {
    if ('IntersectionObserver' in window) {
        const imageObserver = new IntersectionObserver((entries, observer) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    const img = entry.target;
                    img.src = img.dataset.src;
                    img.classList.remove('lazy');
                    observer.unobserve(img);
                }
            });
        });

        document.querySelectorAll('img[data-src]').forEach(img => {
            imageObserver.observe(img);
        });
    }
}

// Initialize scroll effects
function initializeScrollEffects() {
    const observerOptions = {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    };

    const observer = new IntersectionObserver(function(entries) {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('fade-in-up');
            }
        });
    }, observerOptions);

    // Observe elements for animation
    document.querySelectorAll('.card, .feature-item, .stat-card').forEach(el => {
        observer.observe(el);
    });
}

// Initialize form validation
function initializeFormValidation() {
    // Bootstrap form validation
    const forms = document.querySelectorAll('.needs-validation');

    Array.from(forms).forEach(form => {
        form.addEventListener('submit', event => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // Custom email validation
    const emailInputs = document.querySelectorAll('input[type="email"]');
    emailInputs.forEach(input => {
        input.addEventListener('blur', function() {
            validateEmail(this);
        });
    });

    // Custom password validation
    const passwordInputs = document.querySelectorAll('input[type="password"]');
    passwordInputs.forEach(input => {
        input.addEventListener('input', function() {
            validatePassword(this);
        });
    });
}

// Email validation
function validateEmail(input) {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const isValid = emailRegex.test(input.value);

    input.classList.toggle('is-valid', isValid && input.value !== '');
    input.classList.toggle('is-invalid', !isValid && input.value !== '');

    return isValid;
}

// Password validation
function validatePassword(input) {
    const password = input.value;
    const minLength = 6;
    const isValid = password.length >= minLength;

    input.classList.toggle('is-valid', isValid);
    input.classList.toggle('is-invalid', !isValid && password !== '');

    // Update password strength indicator if exists
    const strengthIndicator = input.parentNode.querySelector('.password-strength');
    if (strengthIndicator) {
        updatePasswordStrength(password, strengthIndicator);
    }

    return isValid;
}

// Update password strength indicator
function updatePasswordStrength(password, indicator) {
    let strength = 0;
    let strengthText = '';
    let strengthClass = '';

    if (password.length >= 6) strength++;
    if (password.match(/[a-z]/) && password.match(/[A-Z]/)) strength++;
    if (password.match(/\d/)) strength++;
    if (password.match(/[^a-zA-Z\d]/)) strength++;

    switch (strength) {
        case 0:
        case 1:
            strengthText = 'Faible';
            strengthClass = 'text-danger';
            break;
        case 2:
            strengthText = 'Moyen';
            strengthClass = 'text-warning';
            break;
        case 3:
        case 4:
            strengthText = 'Fort';
            strengthClass = 'text-success';
            break;
    }

    indicator.textContent = strengthText;
    indicator.className = `password-strength ${strengthClass}`;
}

// Show loading spinner
function showLoading(element) {
    if (element) {
        element.innerHTML = '<div class="spinner me-2"></div>Chargement...';
        element.disabled = true;
    }
    isLoading = true;
}

// Hide loading spinner
function hideLoading(element, originalText) {
    if (element) {
        element.innerHTML = originalText;
        element.disabled = false;
    }
    isLoading = false;
}

// Show notification
function showNotification(message, type = 'success', duration = 3000) {
    const toastContainer = document.getElementById('toast-container') || createToastContainer();
    const toast = createToast(message, type);

    toastContainer.appendChild(toast);

    // Show toast
    const bsToast = new bootstrap.Toast(toast);
    bsToast.show();

    // Auto remove after duration
    setTimeout(() => {
        toast.remove();
    }, duration + 500);
}

// Create toast container
function createToastContainer() {
    const container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'position-fixed top-0 end-0 p-3';
    container.style.zIndex = '1055';
    document.body.appendChild(container);
    return container;
}

// Create toast element
function createToast(message, type) {
    const toast = document.createElement('div');
    toast.className = 'toast align-items-center border-0';
    toast.setAttribute('role', 'alert');

    let bgClass = 'bg-success';
    let icon = 'fas fa-check-circle';

    switch (type) {
        case 'error':
        case 'danger':
            bgClass = 'bg-danger';
            icon = 'fas fa-exclamation-circle';
            break;
        case 'warning':
            bgClass = 'bg-warning';
            icon = 'fas fa-exclamation-triangle';
            break;
        case 'info':
            bgClass = 'bg-info';
            icon = 'fas fa-info-circle';
            break;
    }

    toast.classList.add(bgClass, 'text-white');

    toast.innerHTML = `
        <div class="d-flex">
            <div class="toast-body d-flex align-items-center">
                <i class="${icon} me-2"></i>
                ${message}
            </div>
            <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
        </div>
    `;

    return toast;
}

// Format price
function formatPrice(price) {
    return new Intl.NumberFormat('fr-MA', {
        style: 'currency',
        currency: 'MAD',
        minimumFractionDigits: 0
    }).format(price).replace('MAD', 'DH');
}

// Format date
function formatDate(date) {
    return new Intl.DateTimeFormat('fr-MA', {
        year: 'numeric',
        month: 'long',
        day: 'numeric'
    }).format(new Date(date));
}

// Debounce function
function debounce(func, wait, immediate) {
    let timeout;
    return function executedFunction() {
        const context = this;
        const args = arguments;
        const later = function() {
            timeout = null;
            if (!immediate) func.apply(context, args);
        };
        const callNow = immediate && !timeout;
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
        if (callNow) func.apply(context, args);
    };
}

// Throttle function
function throttle(func, limit) {
    let inThrottle;
    return function() {
        const args = arguments;
        const context = this;
        if (!inThrottle) {
            func.apply(context, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

// Search functionality
function initializeSearch() {
    const searchInput = document.querySelector('#search-input');
    const searchResults = document.querySelector('#search-results');

    if (searchInput && searchResults) {
        const debouncedSearch = debounce(performSearch, 300);

        searchInput.addEventListener('input', function() {
            const query = this.value.trim();
            if (query.length >= 2) {
                debouncedSearch(query);
            } else {
                searchResults.innerHTML = '';
                searchResults.style.display = 'none';
            }
        });
    }
}

// Perform search
function performSearch(query) {
    const searchResults = document.querySelector('#search-results');

    showLoading(searchResults);

    fetch(`/api/products/search?q=${encodeURIComponent(query)}`)
        .then(response => response.json())
        .then(products => {
            displaySearchResults(products, searchResults);
        })
        .catch(error => {
            console.error('Search error:', error);
            searchResults.innerHTML = '<div class="p-3 text-danger">Erreur lors de la recherche</div>';
        });
}

// Display search results
function displaySearchResults(products, container) {
    if (products.length === 0) {
        container.innerHTML = '<div class="p-3 text-muted">Aucun produit trouvé</div>';
    } else {
        const resultsHTML = products.map(product => `
            <div class="search-result-item p-2 border-bottom">
                <div class="d-flex align-items-center">
                    <img src="${product.imageUrl || '/images/placeholder.jpg'}" 
                         alt="${product.name}" class="me-3" style="width: 50px; height: 50px; object-fit: cover;">
                    <div class="flex-grow-1">
                        <h6 class="mb-0">${product.name}</h6>
                        <small class="text-muted">${formatPrice(product.price)}</small>
                    </div>
                    <a href="/product/${product.id}" class="btn btn-sm btn-outline-primary">Voir</a>
                </div>
            </div>
        `).join('');

        container.innerHTML = resultsHTML;
    }

    container.style.display = 'block';
}

// Utility functions
const Utils = {
    // Get query parameter
    getQueryParam: function(name) {
        const urlParams = new URLSearchParams(window.location.search);
        return urlParams.get(name);
    },

    // Set query parameter
    setQueryParam: function(name, value) {
        const url = new URL(window.location);
        url.searchParams.set(name, value);
        window.history.pushState({}, '', url);
    },

    // Generate random ID
    generateId: function() {
        return Math.random().toString(36).substr(2, 9);
    },

    // Check if element is in viewport
    isInViewport: function(element) {
        const rect = element.getBoundingClientRect();
        return (
            rect.top >= 0 &&
            rect.left >= 0 &&
            rect.bottom <= (window.innerHeight || document.documentElement.clientHeight) &&
            rect.right <= (window.innerWidth || document.documentElement.clientWidth)
        );
    },

    // Local storage helpers
    storage: {
        set: function(key, value) {
            try {
                localStorage.setItem(key, JSON.stringify(value));
            } catch (e) {
                console.error('Storage error:', e);
            }
        },

        get: function(key) {
            try {
                const item = localStorage.getItem(key);
                return item ? JSON.parse(item) : null;
            } catch (e) {
                console.error('Storage error:', e);
                return null;
            }
        },

        remove: function(key) {
            try {
                localStorage.removeItem(key);
            } catch (e) {
                console.error('Storage error:', e);
            }
        }
    }
};

// Export for global use
window.OutilandApp = {
    showNotification,
    showLoading,
    hideLoading,
    formatPrice,
    formatDate,
    Utils
};