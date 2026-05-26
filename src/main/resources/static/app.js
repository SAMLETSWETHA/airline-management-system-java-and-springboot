/* =========================================================================
   FlyAir Premium Single Page Application (SPA) Engine - app.js
   ========================================================================= */

const BASE_URL = window.location.origin; // Dynamically binds to self on startup

// Client state managers
let currentUser = null;
let currentRole = null; // 'user' or 'admin'
let authHeader = null; // Basic Auth base64 string

// DOM Elements cache
const dom = {
    toast: document.getElementById('toast'),
    brand: document.getElementById('nav-brand'),
    navHome: document.getElementById('nav-home'),
    navFlights: document.getElementById('nav-flights'),
    navHistory: document.getElementById('nav-history'),
    navProfile: document.getElementById('nav-profile'),
    navAdmin: document.getElementById('nav-admin-dashboard'),
    btnLogModal: document.getElementById('btn-login-modal'),
    btnRegModal: document.getElementById('btn-register-modal'),
    btnLogout: document.getElementById('btn-logout'),
    btnAdminLogout: document.getElementById('btn-admin-logout'),
    
    // Auth containers
    authGuest: document.getElementById('auth-nav-guest'),
    authUser: document.getElementById('auth-nav-user'),
    authAdmin: document.getElementById('auth-nav-admin'),
    
    // Modals
    modalLogin: document.getElementById('modal-login'),
    modalRegister: document.getElementById('modal-register'),
    modalBook: document.getElementById('modal-book'),
    modalAdminFlight: document.getElementById('modal-admin-flight'),
    modalDetails: document.getElementById('modal-details'),
    
    // Closers
    closeLogin: document.getElementById('close-login-modal'),
    closeRegister: document.getElementById('close-register-modal'),
    closeBook: document.getElementById('close-book-modal'),
    closeAdminFlight: document.getElementById('close-admin-flight-modal'),
    closeDetails: document.getElementById('close-details-modal'),
    
    // Views
    viewHome: document.getElementById('view-home'),
    viewFlights: document.getElementById('view-flights'),
    viewHistory: document.getElementById('view-history'),
    viewProfile: document.getElementById('view-profile'),
    viewAdmin: document.getElementById('view-admin'),
    
    // Admin Subtabs
    tabFlights: document.getElementById('admin-tab-flights'),
    tabBookings: document.getElementById('admin-tab-bookings'),
    tabPassengers: document.getElementById('admin-tab-passengers'),
    btnTabFlights: document.getElementById('tab-btn-flights'),
    btnTabBookings: document.getElementById('tab-btn-bookings'),
    btnTabPassengers: document.getElementById('tab-btn-passengers'),
    
    // Grids & Tables
    flightsGrid: document.getElementById('flights-grid'),
    historyList: document.getElementById('history-list'),
    adminFlightsTable: document.getElementById('admin-flights-table-body'),
    adminBookingsTable: document.getElementById('admin-bookings-table-body'),
    adminPassengersTable: document.getElementById('admin-passengers-table-body'),
    
    // Dynamic Booking inputs
    btnHeroSearch: document.getElementById('btn-hero-search'),
    btnHeroAdmin: document.getElementById('btn-hero-admin'),
    btnQuickSearch: document.getElementById('btn-quick-search'),
    quickSource: document.getElementById('quick-source'),
    quickDest: document.getElementById('quick-destination'),
    quickSort: document.getElementById('quick-sort'),
    
    flightsSortSelect: document.getElementById('flights-sort-select'),
    filterSource: document.getElementById('filter-source'),
    filterDest: document.getElementById('filter-dest'),
    btnApplyFilters: document.getElementById('btn-apply-filters'),
    btnResetFilters: document.getElementById('btn-reset-filters'),
    
    formLogin: document.getElementById('form-login'),
    formRegister: document.getElementById('form-register'),
    formEditProfile: document.getElementById('form-edit-profile'),
    formBook: document.getElementById('form-book'),
    formAdminFlight: document.getElementById('form-admin-flight'),
    
    // Auth inner elements
    loginUsername: document.getElementById('login-username'),
    loginPassword: document.getElementById('login-password'),
    loginRole: document.getElementById('login-role'),
    regUsername: document.getElementById('reg-username'),
    regEmail: document.getElementById('reg-email'),
    regPhone: document.getElementById('reg-phone'),
    regPassword: document.getElementById('reg-password'),
    
    // Booking inner elements
    bookFlightId: document.getElementById('book-flight-id'),
    bookFlightRoute: document.getElementById('book-flight-route'),
    bookFlightTime: document.getElementById('book-flight-time'),
    bookFlightPrice: document.getElementById('book-flight-price'),
    bookFlightSeats: document.getElementById('book-flight-seats'),
    bookTotalPrice: document.getElementById('book-total-price'),
    btnAddPassenger: document.getElementById('btn-add-passenger'),
    passengerInputsContainer: document.getElementById('passenger-inputs-container'),
    bookSeatPreference: document.getElementById('book-seat-preference'),
    
    // Profile inner elements
    profileUsername: document.getElementById('profile-card-username'),
    profileRole: document.getElementById('profile-card-role'),
    profileJoined: document.getElementById('profile-card-joined'),
    editEmail: document.getElementById('edit-email'),
    editPhone: document.getElementById('edit-phone'),
    editPassword: document.getElementById('edit-password'),
    
    // Admin inner modal elements
    adminFlightModalTitle: document.getElementById('admin-flight-modal-title'),
    btnAdminAddFlightModal: document.getElementById('btn-admin-add-flight-modal'),
    adminFlightId: document.getElementById('admin-flight-id'),
    adminFlNumber: document.getElementById('admin-fl-number'),
    adminFlAirline: document.getElementById('admin-fl-airline'),
    adminFlSource: document.getElementById('admin-fl-source'),
    adminFlDestination: document.getElementById('admin-fl-destination'),
    adminFlDeptTime: document.getElementById('admin-fl-dept-time'),
    adminFlArrTime: document.getElementById('admin-fl-arr-time'),
    adminFlSeats: document.getElementById('admin-fl-seats'),
    adminFlPrice: document.getElementById('admin-fl-price'),
    
    // Details inner element
    detailsContent: document.getElementById('details-content')
};

// =========================================================================
// General Helper Utilities
// =========================================================================

function showToast(message, type = 'success') {
    dom.toast.innerText = message;
    dom.toast.className = `toast toast-${type}`;
    dom.toast.classList.remove('hidden');
    setTimeout(() => {
        dom.toast.classList.add('hidden');
    }, 4000);
}

function formatDate(isoString) {
    if (!isoString) return '...';
    const date = new Date(isoString);
    return date.toLocaleDateString('en-US', {
        month: 'short', day: 'numeric', year: 'numeric',
        hour: '2-digit', minute: '2-digit'
    });
}

function getHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (authHeader) {
        headers['Authorization'] = authHeader;
    }
    return headers;
}

// =========================================================================
// Client State / Authentication Handling
// =========================================================================

function loadSession() {
    const savedUser = localStorage.getItem('flyair_username');
    const savedHeader = localStorage.getItem('flyair_auth');
    const savedRole = localStorage.getItem('flyair_role');

    if (savedUser && savedHeader && savedRole) {
        currentUser = savedUser;
        authHeader = savedHeader;
        currentRole = savedRole;
        applyAuthUI();
    } else {
        resetAuthUI();
    }
}

function applyAuthUI() {
    dom.authGuest.classList.add('hidden');
    if (currentRole === 'admin') {
        dom.authAdmin.classList.remove('hidden');
        dom.authUser.classList.add('hidden');
    } else {
        dom.authUser.classList.remove('hidden');
        dom.authAdmin.classList.add('hidden');
    }
}

function resetAuthUI() {
    currentUser = null;
    authHeader = null;
    currentRole = null;
    localStorage.removeItem('flyair_username');
    localStorage.removeItem('flyair_auth');
    localStorage.removeItem('flyair_role');
    dom.authGuest.classList.remove('hidden');
    dom.authUser.classList.add('hidden');
    dom.authAdmin.classList.add('hidden');
}

// =========================================================================
// View Routing System
// =========================================================================

function navigateTo(targetSectionId) {
    // Hide all sections
    const sections = [dom.viewHome, dom.viewFlights, dom.viewHistory, dom.viewProfile, dom.viewAdmin];
    sections.forEach(s => s.classList.add('hidden'));
    
    // Remove active styles on nav links
    const links = [dom.navHome, dom.navFlights, dom.navHistory, dom.navProfile, dom.navAdmin];
    links.forEach(l => { if(l) l.classList.remove('active'); });

    // Show selected section
    const target = document.getElementById(targetSectionId);
    if (target) {
        target.classList.remove('hidden');
        
        // Match active navigation link
        if (targetSectionId === 'view-home') dom.navHome.classList.add('active');
        if (targetSectionId === 'view-flights') dom.navFlights.classList.add('active');
        if (targetSectionId === 'view-history') {
            dom.navHistory.classList.add('active');
            loadBookingHistory();
        }
        if (targetSectionId === 'view-profile') {
            dom.navProfile.classList.add('active');
            loadProfileDetails();
        }
        if (targetSectionId === 'view-admin') {
            dom.navAdmin.classList.add('active');
            loadAdminPanel();
        }
    }
}

// =========================================================================
// API integrations
// =========================================================================

// Load all flights into UI (Customer / Public Search)
async function fetchAndRenderFlights(source = '', dest = '', sortBy = '') {
    try {
        let url = `${BASE_URL}/api/flights/view-all`;
        if (source || dest) {
            url = `${BASE_URL}/api/flights/search?source=${encodeURIComponent(source)}&destination=${encodeURIComponent(dest)}`;
            if (sortBy) url += `&sortBy=${sortBy}`;
        } else if (sortBy) {
            url += `?sortBy=${sortBy}`;
        }

        const res = await fetch(url, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load flights");
        
        const flights = await res.json();
        renderFlightsGrid(flights);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderFlightsGrid(flights) {
    dom.flightsGrid.innerHTML = '';
    if (flights.length === 0) {
        dom.flightsGrid.innerHTML = `
            <div class="glass text-center p-3 col-span-3">
                <i class="fa-solid fa-plane-slash" style="font-size: 2.5rem; margin-bottom: 12px; color: var(--text-muted)"></i>
                <p>No flights matching your criteria were found. Check back later!</p>
            </div>
        `;
        return;
    }

    flights.forEach(f => {
        const isSoldOut = f.availableSeats === 0;
        const card = document.createElement('div');
        card.className = 'glass flight-card';
        card.innerHTML = `
            <div class="fl-card-header">
                <span class="fl-airline-name">${f.airline}</span>
                <span class="fl-number">${f.flightNumber}</span>
            </div>
            <div class="fl-route-visual">
                <div class="route-node">
                    <div class="route-city">${f.source}</div>
                    <div class="route-time">${formatDate(f.departureTime)}</div>
                </div>
                <div class="route-line">
                    <i class="fa-solid fa-plane"></i>
                </div>
                <div class="route-node">
                    <div class="route-city">${f.destination}</div>
                    <div class="route-time">${formatDate(f.arrivalTime)}</div>
                </div>
            </div>
            <div class="fl-details-list">
                <div class="fl-detail-item"><i class="fa-solid fa-chair"></i> ${f.availableSeats} / ${f.totalSeats} seats</div>
                <div class="fl-detail-item"><i class="fa-solid fa-clock"></i> Duration: Approx. 4h</div>
            </div>
            <div class="fl-card-footer">
                <div>
                    <span class="fl-price-label">Price per passenger</span>
                    <span class="fl-price">$${f.price.toFixed(2)}</span>
                </div>
                <button class="btn btn-primary" onclick="openBookModal(${f.id}, '${f.source} ➔ ${f.destination}', '${formatDate(f.departureTime)}', ${f.price}, ${f.availableSeats})" ${isSoldOut ? 'disabled' : ''}>
                    ${isSoldOut ? 'Sold Out' : 'Book Ticket <i class="fa-solid fa-angle-right"></i>'}
                </button>
            </div>
        `;
        dom.flightsGrid.appendChild(card);
    });
}

// =========================================================================
// Booking Ticket Functionality
// =========================================================================

let passengerIndex = 0;
let flightTicketPrice = 0;

window.openBookModal = function(flightId, routeName, timeString, price, availableSeats) {
    if (!currentUser) {
        showToast("Please log in to book flight tickets", 'error');
        dom.modalLogin.classList.remove('hidden');
        return;
    }
    
    flightTicketPrice = price;
    dom.bookFlightId.value = flightId;
    dom.bookFlightRoute.innerText = routeName;
    dom.bookFlightTime.innerText = timeString;
    dom.bookFlightPrice.innerText = price.toFixed(2);
    dom.bookFlightSeats.innerText = availableSeats;
    dom.bookSeatPreference.value = '';
    
    // Clear old passenger inputs
    dom.passengerInputsContainer.innerHTML = '';
    passengerIndex = 0;
    
    // Automatically add 1st passenger
    addPassengerInputRow();
    
    dom.modalBook.classList.remove('hidden');
};

function addPassengerInputRow() {
    passengerIndex++;
    const row = document.createElement('div');
    row.className = 'passenger-input-row';
    row.id = `passenger-row-${passengerIndex}`;
    row.innerHTML = `
        ${passengerIndex > 1 ? `<button type="button" class="btn-remove-passenger" onclick="removePassengerInputRow(${passengerIndex})"><i class="fa-solid fa-xmark"></i></button>` : ''}
        <h5 class="mb-3">Passenger #${passengerIndex}</h5>
        <div class="form-row">
            <div class="form-group col-md-6">
                <label>Full Name</label>
                <input type="text" class="form-control pass-name" required placeholder="Passenger legal name">
            </div>
            <div class="form-group col-md-6">
                <label>Age</label>
                <input type="number" class="form-control pass-age" required min="0" max="120" placeholder="Age">
            </div>
        </div>
        <div class="form-row">
            <div class="form-group col-md-6">
                <label>Gender</label>
                <select class="form-control pass-gender">
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                </select>
            </div>
            <div class="form-group col-md-6">
                <label>Passport Number</label>
                <input type="text" class="form-control pass-passport" required placeholder="Passport identifier">
            </div>
        </div>
    `;
    dom.passengerInputsContainer.appendChild(row);
    calculateTotalPrice();
}

window.removePassengerInputRow = function(index) {
    const row = document.getElementById(`passenger-row-${index}`);
    if (row) {
        row.remove();
        calculateTotalPrice();
    }
};

function calculateTotalPrice() {
    const passengerCount = dom.passengerInputsContainer.querySelectorAll('.passenger-input-row').length;
    const total = passengerCount * flightTicketPrice;
    dom.bookTotalPrice.innerText = total.toFixed(2);
}

// Submit Booking to Backend
dom.formBook.addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const flightId = dom.bookFlightId.value;
    const seatNumber = dom.bookSeatPreference.value;
    
    // Parse all passenger detail forms
    const passengerRows = dom.passengerInputsContainer.querySelectorAll('.passenger-input-row');
    const passengersList = [];
    
    passengerRows.forEach(row => {
        passengersList.push({
            name: row.querySelector('.pass-name').value,
            age: parseInt(row.querySelector('.pass-age').value),
            gender: row.querySelector('.pass-gender').value,
            passportNumber: row.querySelector('.pass-passport').value
        });
    });

    const payload = {
        flightId: parseInt(flightId),
        passengers: passengersList,
        seatNumber: seatNumber
    };

    try {
        const res = await fetch(`${BASE_URL}/api/bookings/book`, {
            method: 'POST',
            headers: getHeaders(),
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errBody = await res.json();
            throw new Error(errBody.message || "Failed to book ticket");
        }

        const data = await res.json();
        showToast(`Ticket booked! Generated ID: ${data.bookingId} (Adjacent Seats: ${data.seatNumber})`, 'success');
        dom.modalBook.classList.add('hidden');
        navigateTo('view-history'); // Shift to history view
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// =========================================================================
// History, Cancellations & Ticket Details
// =========================================================================

async function loadBookingHistory() {
    try {
        const res = await fetch(`${BASE_URL}/api/bookings/history`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load booking history");
        
        const history = await res.json();
        renderBookingHistory(history);
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function renderBookingHistory(bookings) {
    dom.historyList.innerHTML = '';
    if (bookings.length === 0) {
        dom.historyList.innerHTML = `
            <div class="glass text-center p-3 col-span-2">
                <i class="fa-solid fa-ticket-simple" style="font-size: 2.5rem; margin-bottom: 12px; color: var(--text-muted)"></i>
                <p>You haven't made any ticket reservations yet. Search flights and book now!</p>
            </div>
        `;
        return;
    }

    bookings.forEach(b => {
        const isBooked = b.status === 'BOOKED';
        const card = document.createElement('div');
        card.className = 'glass ticket-card';
        card.innerHTML = `
            <div class="ticket-header">
                <span class="ticket-id">${b.bookingId}</span>
                <span class="ticket-status ${isBooked ? 'status-booked' : 'status-cancelled'}">${b.status}</span>
            </div>
            <div class="ticket-details-summary">
                <div>Route: <span class="ticket-detail-val">${b.flight.source} ➔ ${b.flight.destination}</span></div>
                <div>Flight: <span class="ticket-detail-val">${b.flight.flightNumber}</span></div>
                <div>Departure: <span class="ticket-detail-val">${formatDate(b.flight.departureTime)}</span></div>
                <div>Seats Assigned: <span class="ticket-detail-val">${b.seatNumber}</span></div>
                <div>Price Paid: <span class="ticket-detail-val">$${b.pricePaid.toFixed(2)}</span></div>
                <div>Date Booked: <span class="ticket-detail-val">${formatDate(b.bookingDate)}</span></div>
            </div>
            <div class="passenger-badges">
                ${b.passengers.map(p => `<span class="passenger-badge"><i class="fa-solid fa-user"></i> ${p.name} (Age: ${p.age})</span>`).join('')}
            </div>
            <div>
                ${isBooked ? `<button class="btn btn-outline-danger btn-sm" onclick="cancelTicket('${b.bookingId}')">Cancel Reservation</button>` : ''}
                <button class="btn btn-secondary btn-sm" onclick="viewTicketDetails('${b.bookingId}')">Receipt Particulars</button>
            </div>
        `;
        dom.historyList.appendChild(card);
    });
}

window.cancelTicket = async function(bookingId) {
    if(!confirm(`Are you sure you want to cancel booking: ${bookingId}? This will release the allocated seats.`)) return;

    try {
        const res = await fetch(`${BASE_URL}/api/bookings/cancel/${bookingId}`, {
            method: 'POST',
            headers: getHeaders()
        });

        if (!res.ok) {
            const errBody = await res.json();
            throw new Error(errBody.message || "Failed to cancel booking");
        }

        showToast("Booking successfully cancelled. Seats returned to available pool.", 'success');
        loadBookingHistory();
    } catch (err) {
        showToast(err.message, 'error');
    }
};

window.viewTicketDetails = async function(bookingId) {
    try {
        const res = await fetch(`${BASE_URL}/api/bookings/${bookingId}`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load details");

        const data = await res.json();
        
        dom.detailsContent.innerHTML = `
            <div class="mb-3 text-center">
                <i class="fa-solid fa-plane-departure" style="font-size: 2rem; color: var(--primary-color)"></i>
                <h3 class="mt-3">FlyAir Booking Confirmation</h3>
                <p class="text-muted">Ticket Receipt ID: ${data.bookingId}</p>
            </div>
            <hr style="border: 0; border-top: 1px solid var(--border-glass); margin: 16px 0;">
            <div style="font-size: 0.9rem; line-height: 1.8;">
                <p><strong>Status:</strong> <span class="ticket-status ${data.status === 'BOOKED' ? 'status-booked' : 'status-cancelled'}" style="float: right">${data.status}</span></p>
                <p><strong>Airline Service:</strong> ${data.flight.airline} (${data.flight.flightNumber})</p>
                <p><strong>Route:</strong> ${data.flight.source} ➔ ${data.flight.destination}</p>
                <p><strong>Departure Timing:</strong> ${formatDate(data.flight.departureTime)}</p>
                <p><strong>Arrival Timing:</strong> ${formatDate(data.flight.arrivalTime)}</p>
                <p><strong>Seats Reserved:</strong> <span style="color: var(--primary-color); font-weight: bold">${data.seatNumber}</span></p>
                <p><strong>Total Bill Charged:</strong> $${data.pricePaid.toFixed(2)}</p>
                <p><strong>Booked By Account:</strong> ${data.username}</p>
            </div>
            <hr style="border: 0; border-top: 1px solid var(--border-glass); margin: 16px 0;">
            <h4>Passenger List</h4>
            <ul style="list-style: none; margin-top: 10px;">
                ${data.passengers.map(p => `
                    <li style="padding: 8px; background: rgba(255,255,255,0.02); border: 1px solid var(--border-glass); border-radius: 6px; margin-bottom: 8px;">
                        <strong>${p.name}</strong> - Age: ${p.age} | Gender: ${p.gender} | Passport: ${p.passportNumber}
                    </li>
                `).join('')}
            </ul>
        `;
        dom.modalDetails.classList.remove('hidden');
    } catch (err) {
        showToast(err.message, 'error');
    }
};

// =========================================================================
// Profile Management
// =========================================================================

async function loadProfileDetails() {
    try {
        const res = await fetch(`${BASE_URL}/api/users/profile`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load profile details");

        const user = await res.json();
        
        dom.profileUsername.innerText = user.username;
        dom.profileRole.innerText = user.role;
        dom.profileJoined.innerText = formatDate(user.createdAt);
        
        dom.editEmail.value = user.email;
        dom.editPhone.value = user.phone;
        dom.editPassword.value = '';
    } catch (err) {
        showToast(err.message, 'error');
    }
}

dom.formEditProfile.addEventListener('submit', async (e) => {
    e.preventDefault();

    const payload = {
        email: dom.editEmail.value,
        phone: dom.editPhone.value
    };
    if (dom.editPassword.value.trim() !== '') {
        payload.password = dom.editPassword.value;
    }

    try {
        const res = await fetch(`${BASE_URL}/api/users/profile`, {
            method: 'PUT',
            headers: getHeaders(),
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errBody = await res.json();
            throw new Error(errBody.message || "Failed to update profile");
        }

        const data = await res.json();
        showToast("Profile details updated successfully!", 'success');
        
        // If password was updated, we need to update our cached base64 authentication string
        if (payload.password) {
            const rawCreds = `${currentUser}:${payload.password}`;
            const b64 = btoa(rawCreds);
            authHeader = `Basic ${b64}`;
            localStorage.setItem('flyair_auth', authHeader);
        }
        loadProfileDetails();
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// =========================================================================
// Administrator Dashboard
// =========================================================================

async function loadAdminPanel() {
    // Show flights subtab by default
    showAdminTab('tab-flights');
    
    // Fetch data for all three tables
    loadAdminFlightsTable();
    loadAdminBookingsTable();
    loadAdminPassengersTable();
}

function showAdminTab(tabId) {
    const tabs = [dom.tabFlights, dom.tabBookings, dom.tabPassengers];
    tabs.forEach(t => t.classList.add('hidden'));

    const btns = [dom.btnTabFlights, dom.btnTabBookings, dom.btnTabPassengers];
    btns.forEach(b => b.classList.remove('active'));

    if (tabId === 'tab-flights') {
        dom.tabFlights.classList.remove('hidden');
        dom.btnTabFlights.classList.add('active');
    }
    if (tabId === 'tab-bookings') {
        dom.tabBookings.classList.remove('hidden');
        dom.btnTabBookings.classList.add('active');
    }
    if (tabId === 'tab-passengers') {
        dom.tabPassengers.classList.remove('hidden');
        dom.btnTabPassengers.classList.add('active');
    }
}

async function loadAdminFlightsTable() {
    try {
        const res = await fetch(`${BASE_URL}/api/flights/view-all`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load flights for admin");
        
        const flights = await res.json();
        dom.adminFlightsTable.innerHTML = '';
        
        flights.forEach(f => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><strong>${f.flightNumber}</strong></td>
                <td>${f.airline}</td>
                <td>${f.source} ➔ ${f.destination}</td>
                <td>${formatDate(f.departureTime)}</td>
                <td>${formatDate(f.arrivalTime)}</td>
                <td>${f.availableSeats} / ${f.totalSeats}</td>
                <td>$${f.price.toFixed(2)}</td>
                <td>
                    <button class="btn btn-secondary btn-sm mr-2" onclick="openAdminEditFlight(${f.id})"><i class="fa-solid fa-pen-to-square"></i></button>
                    <button class="btn btn-danger btn-sm" onclick="deleteFlight(${f.id})"><i class="fa-solid fa-trash"></i></button>
                </td>
            `;
            dom.adminFlightsTable.appendChild(tr);
        });
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function loadAdminBookingsTable() {
    try {
        const res = await fetch(`${BASE_URL}/api/admin/bookings`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load global bookings log");

        const bookings = await res.json();
        dom.adminBookingsTable.innerHTML = '';

        bookings.forEach(b => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><span class="ticket-id" style="font-size: 0.9rem">${b.bookingId}</span></td>
                <td><strong>${b.username}</strong></td>
                <td>${b.flight.flightNumber}</td>
                <td>${formatDate(b.bookingDate)}</td>
                <td>${b.seatNumber}</td>
                <td>$${b.pricePaid.toFixed(2)}</td>
                <td><span class="ticket-status ${b.status === 'BOOKED' ? 'status-booked' : 'status-cancelled'}" style="font-size:0.75rem">${b.status}</span></td>
                <td>
                    <button class="btn btn-secondary btn-sm" onclick="viewTicketDetails('${b.bookingId}')"><i class="fa-solid fa-eye"></i></button>
                </td>
            `;
            dom.adminBookingsTable.appendChild(tr);
        });
    } catch (err) {
        showToast(err.message, 'error');
    }
}

async function loadAdminPassengersTable() {
    try {
        const res = await fetch(`${BASE_URL}/api/admin/passengers`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to load passenger roster");

        const passengers = await res.json();
        dom.adminPassengersTable.innerHTML = '';

        passengers.forEach(p => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td><strong>${p.name}</strong></td>
                <td>${p.age}</td>
                <td>${p.gender}</td>
                <td>${p.passportNumber || 'N/A'}</td>
            `;
            dom.adminPassengersTable.appendChild(tr);
        });
    } catch (err) {
        showToast(err.message, 'error');
    }
}

// Add Flight Modal Trigger
dom.btnAdminAddFlightModal.addEventListener('click', () => {
    dom.adminFlightModalTitle.innerHTML = `<i class="fa-solid fa-plane"></i> Add Flight Schedule`;
    dom.adminFlightId.value = '';
    dom.formAdminFlight.reset();
    dom.modalAdminFlight.classList.remove('hidden');
});

// Edit Flight Modal Trigger
window.openAdminEditFlight = async function(id) {
    try {
        const res = await fetch(`${BASE_URL}/api/flights/${id}`, { headers: getHeaders() });
        if (!res.ok) throw new Error("Failed to fetch flight detail");

        const f = await res.json();

        dom.adminFlightModalTitle.innerHTML = `<i class="fa-solid fa-pen-to-square"></i> Modify Flight Particulars`;
        dom.adminFlightId.value = f.id;
        dom.adminFlNumber.value = f.flightNumber;
        dom.adminFlAirline.value = f.airline;
        dom.adminFlSource.value = f.source;
        dom.adminFlDestination.value = f.destination;
        dom.adminFlDeptTime.value = f.departureTime;
        dom.adminFlArrTime.value = f.arrivalTime;
        dom.adminFlSeats.value = f.totalSeats;
        dom.adminFlPrice.value = f.price;

        dom.modalAdminFlight.classList.remove('hidden');
    } catch (err) {
        showToast(err.message, 'error');
    }
};

// Create / Edit Flight Submit handler
dom.formAdminFlight.addEventListener('submit', async (e) => {
    e.preventDefault();

    const id = dom.adminFlightId.value;
    const payload = {
        flightNumber: dom.adminFlNumber.value,
        airline: dom.adminFlAirline.value,
        source: dom.adminFlSource.value,
        destination: dom.adminFlDestination.value,
        departureTime: dom.adminFlDeptTime.value,
        arrivalTime: dom.adminFlArrTime.value,
        totalSeats: parseInt(dom.adminFlSeats.value),
        price: parseFloat(dom.adminFlPrice.value)
    };

    try {
        let res;
        if (id) {
            // Edit Flight
            res = await fetch(`${BASE_URL}/api/flights/${id}`, {
                method: 'PUT',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });
        } else {
            // Add Flight
            res = await fetch(`${BASE_URL}/api/flights`, {
                method: 'POST',
                headers: getHeaders(),
                body: JSON.stringify(payload)
            });
        }

        if (!res.ok) {
            const errBody = await res.json();
            throw new Error(errBody.message || "Failed to save flight details");
        }

        showToast(id ? "Flight details updated successfully!" : "Flight created successfully!", 'success');
        dom.modalAdminFlight.classList.add('hidden');
        loadAdminFlightsTable();
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// Delete Flight API
window.deleteFlight = async function(id) {
    if (!confirm(`Are you sure you want to permanently delete flight ID: ${id}?`)) return;

    try {
        const res = await fetch(`${BASE_URL}/api/flights/${id}`, {
            method: 'DELETE',
            headers: getHeaders()
        });

        if (!res.ok) throw new Error("Failed to delete flight");

        showToast("Flight schedule deleted successfully", 'success');
        loadAdminFlightsTable();
    } catch (err) {
        showToast(err.message, 'error');
    }
};

// =========================================================================
// Form Submissions: Login & Registration
// =========================================================================

// Customer & Admin Log In
dom.formLogin.addEventListener('submit', async (e) => {
    e.preventDefault();

    const username = dom.loginUsername.value;
    const password = dom.loginPassword.value;
    const roleType = dom.loginRole.value;

    const rawCreds = `${username}:${password}`;
    const b64 = btoa(rawCreds);
    const tempHeader = `Basic ${b64}`;

    try {
        let res;
        if (roleType === 'admin') {
            res = await fetch(`${BASE_URL}/api/admin/login`, {
                headers: { 'Authorization': tempHeader }
            });
        } else {
            res = await fetch(`${BASE_URL}/api/users/login`, {
                headers: { 'Authorization': tempHeader }
            });
        }

        if (!res.ok) throw new Error("Invalid username or password");

        currentUser = username;
        authHeader = tempHeader;
        currentRole = roleType;

        // Cache session locally
        localStorage.setItem('flyair_username', currentUser);
        localStorage.setItem('flyair_auth', authHeader);
        localStorage.setItem('flyair_role', currentRole);

        showToast(`Login successful. Welcome back, ${username}!`, 'success');
        applyAuthUI();
        dom.modalLogin.classList.add('hidden');
        
        // Shift views based on roles
        if (currentRole === 'admin') {
            navigateTo('view-admin');
        } else {
            navigateTo('view-flights');
        }
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// Customer Sign Up
dom.formRegister.addEventListener('submit', async (e) => {
    e.preventDefault();

    const payload = {
        username: dom.regUsername.value,
        email: dom.regEmail.value,
        phone: dom.regPhone.value,
        password: dom.regPassword.value
    };

    try {
        const res = await fetch(`${BASE_URL}/api/users/register`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(payload)
        });

        if (!res.ok) {
            const errBody = await res.json();
            throw new Error(errBody.message || "Failed to create account");
        }

        showToast("Registration successful! You can now log in.", 'success');
        dom.modalRegister.classList.add('hidden');
        dom.modalLogin.classList.remove('hidden'); // Transition to login
    } catch (err) {
        showToast(err.message, 'error');
    }
});

// Log Out handlers
dom.btnLogout.addEventListener('click', () => {
    resetAuthUI();
    showToast("Logged out successfully.", 'success');
    navigateTo('view-home');
});
dom.btnAdminLogout.addEventListener('click', () => {
    resetAuthUI();
    showToast("Admin session ended successfully.", 'success');
    navigateTo('view-home');
});

// =========================================================================
// Event Listeners, Modals, Tabs, Search triggers
// =========================================================================

// Modal openings
dom.btnLogModal.addEventListener('click', () => dom.modalLogin.classList.remove('hidden'));
dom.btnRegModal.addEventListener('click', () => dom.modalRegister.classList.remove('hidden'));

// Modal closers
dom.closeLogin.addEventListener('click', () => dom.modalLogin.classList.add('hidden'));
dom.closeRegister.addEventListener('click', () => dom.modalRegister.classList.add('hidden'));
dom.closeBook.addEventListener('click', () => dom.modalBook.classList.add('hidden'));
dom.closeAdminFlight.addEventListener('click', () => dom.modalAdminFlight.classList.add('hidden'));
dom.closeDetails.addEventListener('click', () => dom.modalDetails.classList.add('hidden'));

// Global modal window close clicks
window.addEventListener('click', (e) => {
    if (e.target === dom.modalLogin) dom.modalLogin.classList.add('hidden');
    if (e.target === dom.modalRegister) dom.modalRegister.classList.add('hidden');
    if (e.target === dom.modalBook) dom.modalBook.classList.add('hidden');
    if (e.target === dom.modalAdminFlight) dom.modalAdminFlight.classList.add('hidden');
    if (e.target === dom.modalDetails) dom.modalDetails.classList.add('hidden');
});

// Top Nav link Shift handlers
dom.brand.addEventListener('click', () => navigateTo('view-home'));
dom.navHome.addEventListener('click', () => navigateTo('view-home'));
dom.navFlights.addEventListener('click', () => {
    navigateTo('view-flights');
    fetchAndRenderFlights();
});
dom.navHistory.addEventListener('click', () => navigateTo('view-history'));
dom.navProfile.addEventListener('click', () => navigateTo('view-profile'));
dom.navAdmin.addEventListener('click', () => navigateTo('view-admin'));

// Admin tab subshifts
dom.btnTabFlights.addEventListener('click', () => showAdminTab('tab-flights'));
dom.btnTabBookings.addEventListener('click', () => showAdminTab('tab-bookings'));
dom.btnTabPassengers.addEventListener('click', () => showAdminTab('tab-passengers'));

// Dynamic booking form passengers triggers
dom.btnAddPassenger.addEventListener('click', addPassengerInputRow);

// Home Hero shortcuts
dom.btnHeroSearch.addEventListener('click', () => {
    navigateTo('view-flights');
    fetchAndRenderFlights();
});
dom.btnHeroAdmin.addEventListener('click', () => {
    // Show login model directly for admin login
    dom.loginRole.value = 'admin';
    dom.modalLogin.classList.remove('hidden');
});

// Search Widget Trigger
dom.btnQuickSearch.addEventListener('click', () => {
    const src = dom.quickSource.value.trim();
    const dst = dom.quickDest.value.trim();
    const sort = dom.quickSort.value;
    
    // Sync filters in flights page
    dom.filterSource.value = src;
    dom.filterDest.value = dst;
    dom.flightsSortSelect.value = sort;

    navigateTo('view-flights');
    fetchAndRenderFlights(src, dst, sort);
});

// Dedicated Filter forms trigger
dom.btnApplyFilters.addEventListener('click', () => {
    const src = dom.filterSource.value.trim();
    const dst = dom.filterDest.value.trim();
    const sort = dom.flightsSortSelect.value;
    fetchAndRenderFlights(src, dst, sort);
});

dom.btnResetFilters.addEventListener('click', () => {
    dom.filterSource.value = '';
    dom.filterDest.value = '';
    dom.flightsSortSelect.value = '';
    fetchAndRenderFlights();
});

dom.flightsSortSelect.addEventListener('change', () => {
    const src = dom.filterSource.value.trim();
    const dst = dom.filterDest.value.trim();
    const sort = dom.flightsSortSelect.value;
    fetchAndRenderFlights(src, dst, sort);
});

// =========================================================================
// Initialization on App Boot
// =========================================================================

window.addEventListener('DOMContentLoaded', () => {
    loadSession(); // Load active cookie sessions
    navigateTo('view-home'); // Open Home tab
    
    // Fetch background flights to warm database
    fetchAndRenderFlights();
});
