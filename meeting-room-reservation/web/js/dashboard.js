// Dashboard JavaScript

document.addEventListener('DOMContentLoaded', function() {
    // Check authentication
    if (!requireAuth()) return;

    // Initialize dashboard
    initDashboard();
});

function initDashboard() {
    const user = getCurrentUser();

    // Update user info in header
    document.getElementById('userInfo').textContent = `${user.fullName} (${user.role})`;

    // Show admin tab if user is admin
    if (isAdmin()) {
        document.querySelectorAll('.admin-only').forEach(el => {
            el.style.display = 'block';
        });
    }

    // Set up tab navigation
    setupTabs();

    // Set up admin sub-tabs
    setupAdminTabs();

    // Set up forms
    setupForms();

    // Set minimum date for reservation to today
    const today = new Date().toISOString().split('T')[0];
    document.getElementById('resDate').min = today;
    document.getElementById('resDate').value = today;

    // Load initial data
    loadRooms();
    loadRoomsForSelect();
}

// Tab Navigation
function setupTabs() {
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const tabId = this.dataset.tab;

            // Update active tab button
            document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            // Update active tab content
            document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));
            document.getElementById(tabId).classList.add('active');

            // Load data for the tab
            switch (tabId) {
                case 'rooms':
                    loadRooms();
                    break;
                case 'reservation':
                    loadRoomsForSelect();
                    break;
                case 'myreservations':
                    loadMyReservations();
                    break;
                case 'admin':
                    loadAdminRooms();
                    loadAllReservations();
                    loadStatistics();
                    break;
            }
        });
    });
}

// Admin Sub-tabs
function setupAdminTabs() {
    document.querySelectorAll('.admin-tab-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const tabId = this.dataset.admintab;

            document.querySelectorAll('.admin-tab-btn').forEach(b => b.classList.remove('active'));
            this.classList.add('active');

            document.querySelectorAll('.admin-content').forEach(c => c.classList.remove('active'));
            document.getElementById(tabId).classList.add('active');
        });
    });
}

// Setup Forms
function setupForms() {
    // Reservation form
    document.getElementById('reservationForm').addEventListener('submit', handleCreateReservation);

    // Room form (admin)
    document.getElementById('roomForm').addEventListener('submit', handleSaveRoom);

    // Modify reservation form
    document.getElementById('modifyForm').addEventListener('submit', handleModifyReservation);

    // Room type filter
    document.getElementById('roomTypeFilter').addEventListener('change', function() {
        loadRooms(this.value);
    });
}

// ==================== ROOMS ====================

async function loadRooms(typeFilter = '') {
    const container = document.getElementById('roomsList');
    container.innerHTML = '<div class="loading">Loading rooms...</div>';

    try {
        let result;
        if (typeFilter) {
            result = await api.rooms.getByType(typeFilter);
        } else {
            result = await api.rooms.getAll();
        }

        if (result.success && result.data) {
            displayRooms(result.data);
        } else {
            container.innerHTML = '<p>No rooms found.</p>';
        }
    } catch (error) {
        container.innerHTML = '<p>Error loading rooms.</p>';
        console.error('Error loading rooms:', error);
    }
}

function displayRooms(rooms) {
    const container = document.getElementById('roomsList');

    if (rooms.length === 0) {
        container.innerHTML = '<p>No rooms available.</p>';
        return;
    }

    container.innerHTML = rooms.map(room => `
        <div class="room-card">
            <div class="room-card-header">
                <h3>${room.name}</h3>
                <span class="room-type-badge">${room.roomType}</span>
            </div>
            <div class="room-card-body">
                <div class="room-info">
                    <span class="room-capacity">${room.capacity} persons</span>
                </div>
                <div class="room-equipment">
                    ${room.hasWhiteboard ? '<span class="equipment-tag">Whiteboard</span>' : ''}
                    ${room.hasProjector ? '<span class="equipment-tag">Projector</span>' : ''}
                    ${room.hasVideoConference ? '<span class="equipment-tag">Video Conference</span>' : ''}
                    ${room.hasMicrophone ? '<span class="equipment-tag">Microphone</span>' : ''}
                    ${room.hasPresentationScreen ? '<span class="equipment-tag">Presentation Screen</span>' : ''}
                </div>
                ${room.description ? `<p>${room.description}</p>` : ''}
            </div>
            <div class="room-card-footer">
                <button class="btn btn-primary" onclick="quickReserve(${room.id}, '${room.name}')">
                    Reserve Now
                </button>
            </div>
        </div>
    `).join('');
}

function quickReserve(roomId, roomName) {
    // Switch to reservation tab
    document.querySelector('[data-tab="reservation"]').click();

    // Pre-select the room
    document.getElementById('resRoom').value = roomId;
}

async function loadRoomsForSelect() {
    try {
        const result = await api.rooms.getAll();
        if (result.success && result.data) {
            const select = document.getElementById('resRoom');
            select.innerHTML = '<option value="">-- Select a Room --</option>';
            result.data.forEach(room => {
                select.innerHTML += `<option value="${room.id}">${room.name} (${room.roomType} - ${room.capacity} persons)</option>`;
            });
        }
    } catch (error) {
        console.error('Error loading rooms for select:', error);
    }
}

// ==================== RESERVATIONS ====================

async function checkAvailability() {
    const roomId = document.getElementById('resRoom').value;
    const date = document.getElementById('resDate').value;
    const startTime = document.getElementById('resStartTime').value;
    const endTime = document.getElementById('resEndTime').value;

    const resultDiv = document.getElementById('availabilityResult');

    if (!roomId || !date || !startTime || !endTime) {
        resultDiv.className = 'availability-result unavailable';
        resultDiv.textContent = 'Please fill in all fields';
        return;
    }

    try {
        const result = await api.rooms.checkAvailability(roomId, date, startTime, endTime);

        if (result.success && result.data) {
            if (result.data.available) {
                resultDiv.className = 'availability-result available';
                resultDiv.textContent = 'Room is available for the selected time slot!';
            } else {
                let message = 'Room is not available for the selected time slot.';
                if (result.data.suggestedTimeSlots && result.data.suggestedTimeSlots.length > 0) {
                    message += '\n\nSuggested time slots: ' + result.data.suggestedTimeSlots.join(', ');
                }
                resultDiv.className = 'availability-result unavailable';
                resultDiv.textContent = message;
            }
        }
    } catch (error) {
        resultDiv.className = 'availability-result unavailable';
        resultDiv.textContent = 'Error checking availability';
    }
}

async function handleCreateReservation(e) {
    e.preventDefault();

    const user = getCurrentUser();
    const roomId = document.getElementById('resRoom').value;
    const date = document.getElementById('resDate').value;
    const startTime = document.getElementById('resStartTime').value;
    const endTime = document.getElementById('resEndTime').value;
    const title = document.getElementById('resTitle').value;
    const notes = document.getElementById('resNotes').value;

    const errorDiv = document.getElementById('reservationError');
    const successDiv = document.getElementById('reservationSuccess');
    errorDiv.textContent = '';
    successDiv.textContent = '';

    // Validation
    if (!roomId || !date || !startTime || !endTime || !title) {
        errorDiv.textContent = 'Please fill in all required fields';
        return;
    }

    console.log('Creating reservation:', { userId: user.id, roomId, title, date, startTime, endTime });

    try {
        const result = await api.reservations.create({
            userId: user.id,
            roomId: parseInt(roomId),
            title: title,
            reservationDate: date,
            startTime: startTime,
            endTime: endTime,
            notes: notes || ''
        });

        console.log('Reservation result:', result);

        if (result.success) {
            successDiv.textContent = 'Reservation created successfully!';
            document.getElementById('reservationForm').reset();
            document.getElementById('availabilityResult').className = 'availability-result';
            showToast('Reservation created successfully!', 'success');

            // Reset date to today
            const today = new Date().toISOString().split('T')[0];
            document.getElementById('resDate').value = today;

            // Reload rooms for select
            loadRoomsForSelect();
        } else {
            errorDiv.textContent = result.message || 'Failed to create reservation';
        }
    } catch (error) {
        console.error('Reservation error:', error);
        errorDiv.textContent = 'Error creating reservation: ' + (error.message || 'Unknown error');
    }
}

async function loadMyReservations() {
    const user = getCurrentUser();
    const tbody = document.getElementById('myReservationsBody');
    tbody.innerHTML = '<tr><td colspan="7">Loading...</td></tr>';

    try {
        const result = await api.reservations.getByUser(user.id);

        if (result.success && result.data) {
            displayMyReservations(result.data);
        } else {
            tbody.innerHTML = '<tr><td colspan="7">No reservations found.</td></tr>';
        }
    } catch (error) {
        tbody.innerHTML = '<tr><td colspan="7">Error loading reservations.</td></tr>';
        console.error('Error:', error);
    }
}

function displayMyReservations(reservations) {
    const tbody = document.getElementById('myReservationsBody');

    if (reservations.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7">No reservations found.</td></tr>';
        return;
    }

    tbody.innerHTML = reservations.map(res => `
        <tr>
            <td>${res.id}</td>
            <td>${res.roomName || 'Room ' + res.roomId}</td>
            <td>${res.reservationDate}</td>
            <td>${formatTime(res.startTime)} - ${formatTime(res.endTime)}</td>
            <td>${res.title || '-'}</td>
            <td class="status-${res.status?.toLowerCase() || 'active'}">${res.status || 'ACTIVE'}</td>
            <td>
                ${res.status === 'ACTIVE' ? `
                    <button class="btn btn-secondary action-btn" onclick="showModifyModal(${res.id}, ${res.roomId}, '${res.title || ''}', '${res.reservationDate}', '${res.startTime}', '${res.endTime}')">Modify</button>
                    <button class="btn btn-danger action-btn" onclick="cancelReservation(${res.id})">Cancel</button>
                ` : '-'}
            </td>
        </tr>
    `).join('');
}

async function cancelReservation(reservationId) {
    if (!confirm('Are you sure you want to cancel this reservation?')) {
        return;
    }

    const user = getCurrentUser();

    try {
        const result = await api.reservations.cancel(reservationId, user.id);

        if (result.success) {
            showToast('Reservation cancelled successfully', 'success');
            loadMyReservations();
        } else {
            showToast(result.message || 'Failed to cancel reservation', 'error');
        }
    } catch (error) {
        showToast('Error cancelling reservation', 'error');
    }
}

// ==================== MODIFY RESERVATION ====================

function showModifyModal(resId, roomId, title, date, startTime, endTime) {
    document.getElementById('modifyResId').value = resId;
    document.getElementById('modifyRoomId').value = roomId;
    document.getElementById('modifyTitle').value = title;
    document.getElementById('modifyDate').value = date;
    document.getElementById('modifyStartTime').value = formatTime(startTime);
    document.getElementById('modifyEndTime').value = formatTime(endTime);

    document.getElementById('modifyModal').classList.add('show');
}

function closeModifyModal() {
    document.getElementById('modifyModal').classList.remove('show');
    document.getElementById('modifyError').textContent = '';
}

async function handleModifyReservation(e) {
    e.preventDefault();

    const user = getCurrentUser();
    const resId = document.getElementById('modifyResId').value;
    const roomId = document.getElementById('modifyRoomId').value;
    const title = document.getElementById('modifyTitle').value;
    const date = document.getElementById('modifyDate').value;
    const startTime = document.getElementById('modifyStartTime').value;
    const endTime = document.getElementById('modifyEndTime').value;

    try {
        const result = await api.reservations.update(resId, {
            userId: user.id,
            roomId: parseInt(roomId),
            title: title,
            reservationDate: date,
            startTime: startTime,
            endTime: endTime,
            notes: ''
        });

        if (result.success) {
            showToast('Reservation updated successfully', 'success');
            closeModifyModal();
            loadMyReservations();
        } else {
            document.getElementById('modifyError').textContent = result.message || 'Failed to update';
        }
    } catch (error) {
        document.getElementById('modifyError').textContent = 'Error updating reservation';
    }
}

// ==================== ADMIN FUNCTIONS ====================

async function loadAdminRooms() {
    const tbody = document.getElementById('adminRoomsBody');
    tbody.innerHTML = '<tr><td colspan="7">Loading...</td></tr>';

    try {
        const result = await api.rooms.getAll();

        if (result.success && result.data) {
            displayAdminRooms(result.data);
        } else {
            tbody.innerHTML = '<tr><td colspan="7">No rooms found.</td></tr>';
        }
    } catch (error) {
        tbody.innerHTML = '<tr><td colspan="7">Error loading rooms.</td></tr>';
    }
}

function displayAdminRooms(rooms) {
    const tbody = document.getElementById('adminRoomsBody');

    if (rooms.length === 0) {
        tbody.innerHTML = '<tr><td colspan="7">No rooms found.</td></tr>';
        return;
    }

    tbody.innerHTML = rooms.map(room => {
        const equipment = [];
        if (room.hasWhiteboard) equipment.push('Whiteboard');
        if (room.hasProjector) equipment.push('Projector');
        if (room.hasVideoConference) equipment.push('Video Conf');
        if (room.hasMicrophone) equipment.push('Microphone');
        if (room.hasPresentationScreen) equipment.push('Screen');

        return `
            <tr>
                <td>${room.id}</td>
                <td>${room.name}</td>
                <td>${room.roomType}</td>
                <td>${room.capacity}</td>
                <td>${equipment.join(', ') || 'None'}</td>
                <td>${room.active !== false ? 'Yes' : 'No'}</td>
                <td>
                    <button class="btn btn-secondary action-btn" onclick="editRoom(${room.id})">Edit</button>
                    <button class="btn btn-danger action-btn" onclick="deleteRoom(${room.id}, '${room.name}')">Delete</button>
                </td>
            </tr>
        `;
    }).join('');
}

async function loadAllReservations() {
    const user = getCurrentUser();
    const tbody = document.getElementById('allReservationsBody');
    tbody.innerHTML = '<tr><td colspan="8">Loading...</td></tr>';

    try {
        const result = await api.reservations.getAll(user.id);

        if (result.success && result.data) {
            displayAllReservations(result.data);
        } else {
            tbody.innerHTML = '<tr><td colspan="8">No reservations found.</td></tr>';
        }
    } catch (error) {
        tbody.innerHTML = '<tr><td colspan="8">Error loading reservations.</td></tr>';
    }
}

function displayAllReservations(reservations) {
    const tbody = document.getElementById('allReservationsBody');

    if (reservations.length === 0) {
        tbody.innerHTML = '<tr><td colspan="8">No reservations found.</td></tr>';
        return;
    }

    tbody.innerHTML = reservations.map(res => `
        <tr>
            <td>${res.id}</td>
            <td>${res.userName || 'User ' + res.userId}</td>
            <td>${res.roomName || 'Room ' + res.roomId}</td>
            <td>${res.reservationDate}</td>
            <td>${formatTime(res.startTime)} - ${formatTime(res.endTime)}</td>
            <td>${res.title || '-'}</td>
            <td class="status-${res.status?.toLowerCase() || 'active'}">${res.status || 'ACTIVE'}</td>
            <td>
                ${res.status === 'ACTIVE' ? `
                    <button class="btn btn-danger action-btn" onclick="adminCancelReservation(${res.id})">Cancel</button>
                ` : '-'}
            </td>
        </tr>
    `).join('');
}

async function adminCancelReservation(reservationId) {
    if (!confirm('Are you sure you want to cancel this reservation?')) {
        return;
    }

    const user = getCurrentUser();

    try {
        const result = await api.reservations.cancel(reservationId, user.id);

        if (result.success) {
            showToast('Reservation cancelled', 'success');
            loadAllReservations();
        } else {
            showToast(result.message || 'Failed to cancel', 'error');
        }
    } catch (error) {
        showToast('Error cancelling reservation', 'error');
    }
}

async function loadStatistics() {
    try {
        const roomsResult = await api.rooms.getAll();

        if (roomsResult.success && roomsResult.data) {
            const rooms = roomsResult.data;
            document.getElementById('statTotalRooms').textContent = rooms.length;

            let small = 0, medium = 0, large = 0;
            rooms.forEach(r => {
                if (r.roomType === 'SMALL') small++;
                else if (r.roomType === 'MEDIUM') medium++;
                else if (r.roomType === 'LARGE') large++;
            });

            document.getElementById('statSmallRooms').textContent = small;
            document.getElementById('statMediumRooms').textContent = medium;
            document.getElementById('statLargeRooms').textContent = large;
        }

        // Load reservations stats
        const user = getCurrentUser();
        const resResult = await api.reservations.getAll(user.id);

        if (resResult.success && resResult.data) {
            document.getElementById('statTotalReservations').textContent = resResult.data.length;
            const active = resResult.data.filter(r => r.status === 'ACTIVE').length;
            document.getElementById('statActiveReservations').textContent = active;
        }
    } catch (error) {
        console.error('Error loading statistics:', error);
    }
}

// ==================== ROOM MANAGEMENT ====================

function showAddRoomModal() {
    document.getElementById('roomModalTitle').textContent = 'Add New Room';
    document.getElementById('roomSubmitBtn').textContent = 'Add Room';
    document.getElementById('roomId').value = '';
    document.getElementById('roomForm').reset();
    document.getElementById('roomModal').classList.add('show');
}

async function editRoom(roomId) {
    try {
        const result = await api.rooms.getById(roomId);

        if (result.success && result.data) {
            const room = result.data;
            document.getElementById('roomModalTitle').textContent = 'Edit Room';
            document.getElementById('roomSubmitBtn').textContent = 'Save Changes';
            document.getElementById('roomId').value = room.id;
            document.getElementById('roomName').value = room.name;
            document.getElementById('roomType').value = room.roomType;
            document.getElementById('roomCapacity').value = room.capacity;
            document.getElementById('hasWhiteboard').checked = room.hasWhiteboard;
            document.getElementById('hasProjector').checked = room.hasProjector;
            document.getElementById('hasVideoConference').checked = room.hasVideoConference;
            document.getElementById('hasMicrophone').checked = room.hasMicrophone;
            document.getElementById('hasPresentationScreen').checked = room.hasPresentationScreen;
            document.getElementById('roomDescription').value = room.description || '';

            document.getElementById('roomModal').classList.add('show');
        }
    } catch (error) {
        showToast('Error loading room details', 'error');
    }
}

function closeRoomModal() {
    document.getElementById('roomModal').classList.remove('show');
    document.getElementById('roomError').textContent = '';
}

async function handleSaveRoom(e) {
    e.preventDefault();

    const user = getCurrentUser();
    const roomId = document.getElementById('roomId').value;
    const roomData = {
        name: document.getElementById('roomName').value,
        roomType: document.getElementById('roomType').value,
        capacity: parseInt(document.getElementById('roomCapacity').value),
        hasWhiteboard: document.getElementById('hasWhiteboard').checked,
        hasProjector: document.getElementById('hasProjector').checked,
        hasVideoConference: document.getElementById('hasVideoConference').checked,
        hasMicrophone: document.getElementById('hasMicrophone').checked,
        hasPresentationScreen: document.getElementById('hasPresentationScreen').checked,
        description: document.getElementById('roomDescription').value
    };

    try {
        let result;
        if (roomId) {
            result = await api.rooms.update(roomId, roomData, user.id);
        } else {
            result = await api.rooms.create(roomData, user.id);
        }

        if (result.success) {
            showToast(roomId ? 'Room updated successfully' : 'Room created successfully', 'success');
            closeRoomModal();
            loadAdminRooms();
            loadRooms();
            loadRoomsForSelect();
        } else {
            document.getElementById('roomError').textContent = result.message || 'Failed to save room';
        }
    } catch (error) {
        document.getElementById('roomError').textContent = 'Error saving room';
    }
}

async function deleteRoom(roomId, roomName) {
    if (!confirm(`Are you sure you want to delete room "${roomName}"?`)) {
        return;
    }

    const user = getCurrentUser();

    try {
        const result = await api.rooms.delete(roomId, user.id);

        if (result.success) {
            showToast('Room deleted successfully', 'success');
            loadAdminRooms();
            loadRooms();
            loadRoomsForSelect();
        } else {
            showToast(result.message || 'Failed to delete room', 'error');
        }
    } catch (error) {
        showToast('Error deleting room', 'error');
    }
}

// Logout function
function logout() {
    clearCurrentUser();
    window.location.href = 'index.html';
}
