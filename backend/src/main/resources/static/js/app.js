// Global variables
let currentUser = null;
let currentPage = 0;
let currentSize = 10;
let totalPages = 0;

// API Configuration
const API_BASE = window.location.origin;
const API_ENDPOINTS = {
    AUTH: {
        LOGIN: '/api/auth/login',
        REGISTER: '/api/auth/register'
    },
    PRODUCTS: {
        PUBLIC: '/api/products/public',
        CREATE: '/api/products',
        UPLOAD: '/api/products/upload',
        SEARCH: '/api/products/public/search'
    }
};

// DOM Elements
const elements = {
    loading: document.getElementById('loading'),
    alert: document.getElementById('alert'),
    loginBtn: document.getElementById('loginBtn'),
    registerBtn: document.getElementById('registerBtn'),
    profileBtn: document.getElementById('profileBtn'),
    logoutBtn: document.getElementById('logoutBtn')
};

// Initialize application
document.addEventListener('DOMContentLoaded', function() {
    initializeApp();
    setupEventListeners();
    checkAuthStatus();
});

// Initialize application
function initializeApp() {
    // Check if user is already logged in
    const token = localStorage.getItem('jwt_token');
    if (token) {
        currentUser = JSON.parse(localStorage.getItem('user_info') || '{}');
        updateNavigation();
    }
}

// Setup event listeners
function setupEventListeners() {
    // Navigation
    document.querySelectorAll('.nav-link').forEach(link => {
        link.addEventListener('click', function(e) {
            e.preventDefault();
            const page = this.getAttribute('data-page');
            if (page) {
                showPage(page);
            }
        });
    });

    // Forms
    document.getElementById('loginForm').addEventListener('submit', handleLogin);
    document.getElementById('registerForm').addEventListener('submit', handleRegister);
    document.getElementById('addProductForm').addEventListener('submit', handleAddProduct);

    // Search
    document.getElementById('searchInput').addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            searchProducts();
        }
    });

    // Logout
    elements.logoutBtn.addEventListener('click', handleLogout);
}

// Navigation functions
function showPage(pageName) {
    // Hide all pages
    document.querySelectorAll('.page').forEach(page => {
        page.classList.remove('active');
    });

    // Show selected page
    const targetPage = document.getElementById(pageName + '-page');
    if (targetPage) {
        targetPage.classList.add('active');
    }

    // Update navigation active state
    document.querySelectorAll('.nav-link').forEach(link => {
        link.classList.remove('active');
    });
    document.querySelector(`[data-page="${pageName}"]`)?.classList.add('active');

    // Load page-specific content
    switch (pageName) {
        case 'products':
            loadProducts();
            break;
        case 'profile':
            loadProfile();
            break;
    }
}

// Authentication functions
async function handleLogin(e) {
    e.preventDefault();
    showLoading();

    const username = document.getElementById('loginUsername').value;
    const password = document.getElementById('loginPassword').value;

    try {
        const response = await fetch(API_BASE + API_ENDPOINTS.AUTH.LOGIN, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ username, password })
        });

        const data = await response.json();

        if (response.ok) {
            // Store token and user info
            localStorage.setItem('jwt_token', data.token);
            localStorage.setItem('user_info', JSON.stringify({
                id: data.id,
                username: data.username,
                email: data.email,
                role: data.role
            }));

            currentUser = {
                id: data.id,
                username: data.username,
                email: data.email,
                role: data.role
            };

            updateNavigation();
            showAlert('Connexion réussie !', 'success');
            showPage('home');
            
            // Clear form
            document.getElementById('loginForm').reset();
        } else {
            showAlert(data.error || 'Échec de la connexion', 'error');
        }
    } catch (error) {
        showAlert('Erreur réseau. Veuillez réessayer.', 'error');
    } finally {
        hideLoading();
    }
}

async function handleRegister(e) {
    e.preventDefault();
    showLoading();

    const formData = {
        username: document.getElementById('registerUsername').value,
        email: document.getElementById('registerEmail').value,
        password: document.getElementById('registerPassword').value,
        firstName: document.getElementById('registerFirstName').value,
        lastName: document.getElementById('registerLastName').value,
        telephone: document.getElementById('registerTelephone').value
    };

    try {
        const response = await fetch(API_BASE + API_ENDPOINTS.AUTH.REGISTER, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(formData)
        });

        const data = await response.json();

        if (response.ok) {
            showAlert('Inscription réussie ! Veuillez vous connecter.', 'success');
            showPage('login');
            document.getElementById('registerForm').reset();
        } else {
            showAlert(data.error || 'Échec de l\'inscription', 'error');
        }
    } catch (error) {
        showAlert('Erreur réseau. Veuillez réessayer.', 'error');
    } finally {
        hideLoading();
    }
}

function handleLogout() {
    localStorage.removeItem('jwt_token');
    localStorage.removeItem('user_info');
    currentUser = null;
    updateNavigation();
    showPage('home');
    showAlert('Logged out successfully', 'info');
}

function checkAuthStatus() {
    const token = localStorage.getItem('jwt_token');
    if (token) {
        currentUser = JSON.parse(localStorage.getItem('user_info') || '{}');
        updateNavigation();
    }
}

function updateNavigation() {
    if (currentUser && currentUser.username) {
        elements.loginBtn.style.display = 'none';
        elements.registerBtn.style.display = 'none';
        elements.profileBtn.style.display = 'inline-block';
        elements.logoutBtn.style.display = 'inline-block';
    } else {
        elements.loginBtn.style.display = 'inline-block';
        elements.registerBtn.style.display = 'inline-block';
        elements.profileBtn.style.display = 'none';
        elements.logoutBtn.style.display = 'none';
    }
}

// Product functions
async function loadProducts() {
    showLoading();
    
    try {
        const response = await fetch(`${API_BASE}${API_ENDPOINTS.PRODUCTS.PUBLIC}?page=${currentPage}&size=${currentSize}`);
        const data = await response.json();

        if (response.ok) {
            displayProducts(data.content);
            updatePagination(data.totalPages, data.totalElements);
        } else {
            showAlert('Impossible de charger les produits', 'error');
        }
    } catch (error) {
        showAlert('Network error. Please try again.', 'error');
    } finally {
        hideLoading();
    }
}

function displayProducts(products) {
    const productsGrid = document.getElementById('products-grid');
    
    if (products.length === 0) {
        productsGrid.innerHTML = '<p class="text-center">No products found.</p>';
        return;
    }

    productsGrid.innerHTML = products.map(product => `
        <div class="product-card">
            <img src="${product.imageUrl.startsWith('http') ? product.imageUrl : API_BASE + product.imageUrl}" 
                 alt="${product.name}" 
                 class="product-image"
                 onerror="this.src='https://via.placeholder.com/300x200?text=No+Image'">
            <div class="product-info">
                <h3 class="product-name">${product.name}</h3>
                <p class="product-description">${product.description}</p>
                <div class="product-meta">
                    <span class="product-price">$${product.price}</span>
                    <span class="product-stock">Stock: ${product.stockQuantity}</span>
                </div>
                ${product.category ? `<span class="product-category">${product.category}</span>` : ''}
            </div>
        </div>
    `).join('');
}

function updatePagination(totalPages, totalElements) {
    totalPages = totalPages;
    document.getElementById('pageInfo').textContent = `Page ${currentPage + 1} of ${totalPages}`;
    document.getElementById('prevBtn').disabled = currentPage === 0;
    document.getElementById('nextBtn').disabled = currentPage >= totalPages - 1;
}

function previousPage() {
    if (currentPage > 0) {
        currentPage--;
        loadProducts();
    }
}

function nextPage() {
    if (currentPage < totalPages - 1) {
        currentPage++;
        loadProducts();
    }
}

async function searchProducts() {
    const keyword = document.getElementById('searchInput').value.trim();
    if (!keyword) {
        loadProducts();
        return;
    }

    showLoading();
    
    try {
        const response = await fetch(`${API_BASE}${API_ENDPOINTS.PRODUCTS.SEARCH}?keyword=${encodeURIComponent(keyword)}&page=${currentPage}&size=${currentSize}`);
        const data = await response.json();

        if (response.ok) {
            displayProducts(data.content);
            updatePagination(data.totalPages, data.totalElements);
        } else {
            showAlert('Search failed', 'error');
        }
    } catch (error) {
        showAlert('Network error. Please try again.', 'error');
    } finally {
        hideLoading();
    }
}

async function handleAddProduct(e) {
    e.preventDefault();
    
    if (!currentUser) {
        showAlert('Please login to add products', 'error');
        return;
    }

    showLoading();

    const formData = new FormData();
    formData.append('name', document.getElementById('productName').value);
    formData.append('description', document.getElementById('productDescription').value);
    formData.append('price', document.getElementById('productPrice').value);
    formData.append('stockQuantity', document.getElementById('productStock').value);
    formData.append('category', document.getElementById('productCategory').value);
    
    const imageFile = document.getElementById('productImage').files[0];
    if (imageFile) {
        formData.append('image', imageFile);
    }

    try {
        const token = localStorage.getItem('jwt_token');
        const response = await fetch(API_BASE + API_ENDPOINTS.PRODUCTS.UPLOAD, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${token}`
            },
            body: formData
        });

        const data = await response.json();

        if (response.ok) {
            showAlert('Product created successfully!', 'success');
            document.getElementById('addProductForm').reset();
            showPage('products');
        } else {
            showAlert(data.error || 'Impossible de créer le produit', 'error');
        }
    } catch (error) {
        showAlert('Network error. Please try again.', 'error');
    } finally {
        hideLoading();
    }
}

// Profile functions
async function loadProfile() {
    if (!currentUser) {
        showAlert('Please login to view profile', 'error');
        return;
    }

    const profileInfo = document.getElementById('profileInfo');
    profileInfo.innerHTML = `
        <div class="profile-field">
            <span class="profile-label">Username:</span>
            <span class="profile-value">${currentUser.username}</span>
        </div>
        <div class="profile-field">
            <span class="profile-label">Email:</span>
            <span class="profile-value">${currentUser.email}</span>
        </div>
        <div class="profile-field">
            <span class="profile-label">Role:</span>
            <span class="profile-value">${currentUser.role}</span>
        </div>
        <div class="profile-field">
            <span class="profile-label">User ID:</span>
            <span class="profile-value">${currentUser.id}</span>
        </div>
    `;
}

// Utility functions
function showLoading() {
    elements.loading.style.display = 'flex';
}

function hideLoading() {
    elements.loading.style.display = 'none';
}

function showAlert(message, type = 'info') {
    elements.alert.textContent = message;
    elements.alert.className = `alert ${type}`;
    elements.alert.style.display = 'block';
    
    setTimeout(() => {
        elements.alert.style.display = 'none';
    }, 5000);
}

// Error handling
window.addEventListener('error', function(e) {
    console.error('Global error:', e.error);
    showAlert('Une erreur inattendue s\'est produite', 'error');
});

// Network status
window.addEventListener('online', function() {
    showAlert('Connection restored', 'success');
});

window.addEventListener('offline', function() {
    showAlert('No internet connection', 'error');
});
