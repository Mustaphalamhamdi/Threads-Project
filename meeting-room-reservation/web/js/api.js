// API Service for REST calls

const api = {
    // GET request
    async get(endpoint) {
        try {
            const response = await fetch(`${API_CONFIG.REST_BASE_URL}${endpoint}`);
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('API GET error:', error);
            throw error;
        }
    },

    // POST request
    async post(endpoint, data) {
        try {
            const response = await fetch(`${API_CONFIG.REST_BASE_URL}${endpoint}`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('API POST error:', error);
            throw error;
        }
    },

    // PUT request
    async put(endpoint, data) {
        try {
            const response = await fetch(`${API_CONFIG.REST_BASE_URL}${endpoint}`, {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(data)
            });
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('API PUT error:', error);
            throw error;
        }
    },

    // DELETE request
    async delete(endpoint) {
        try {
            const response = await fetch(`${API_CONFIG.REST_BASE_URL}${endpoint}`, {
                method: 'DELETE'
            });
            if (!response.ok) {
                const errorText = await response.text();
                throw new Error(errorText || `HTTP error ${response.status}`);
            }
            return await response.json();
        } catch (error) {
            console.error('API DELETE error:', error);
            throw error;
        }
    },

    // Room APIs
    rooms: {
        async getAll() {
            return api.get('/rooms');
        },

        async getById(id) {
            return api.get(`/rooms/${id}`);
        },

        async getByType(type) {
            return api.get(`/rooms/type/${type}`);
        },

        async checkAvailability(roomId, date, startTime, endTime) {
            return api.get(`/rooms/${roomId}/availability?date=${date}&startTime=${startTime}&endTime=${endTime}`);
        },

        async getAvailable(date, startTime, endTime) {
            return api.get(`/rooms/available?date=${date}&startTime=${startTime}&endTime=${endTime}`);
        },

        async create(roomData, adminUserId) {
            return api.post(`/rooms?adminUserId=${adminUserId}`, roomData);
        },

        async update(roomId, roomData, adminUserId) {
            return api.put(`/rooms/${roomId}?adminUserId=${adminUserId}`, roomData);
        },

        async delete(roomId, adminUserId) {
            return api.delete(`/rooms/${roomId}?adminUserId=${adminUserId}`);
        }
    },

    // Reservation APIs
    reservations: {
        async getByUser(userId) {
            return api.get(`/reservations?userId=${userId}`);
        },

        async getAll(adminUserId) {
            return api.get(`/reservations/all?adminUserId=${adminUserId}`);
        },

        async getById(id) {
            return api.get(`/reservations/${id}`);
        },

        async getByRoom(roomId, date) {
            return api.get(`/reservations/room/${roomId}?date=${date}`);
        },

        async create(data) {
            return api.post('/reservations', data);
        },

        async update(reservationId, data) {
            return api.put(`/reservations/${reservationId}`, data);
        },

        async cancel(reservationId, userId) {
            return api.delete(`/reservations/${reservationId}?userId=${userId}`);
        }
    }
};

// SOAP Service for creating reservations
const soapService = {
    async createReservation(userId, roomId, title, date, startTime, endTime, notes) {
        const soapRequest = `<?xml version="1.0" encoding="UTF-8"?>
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                          xmlns:soap="http://soap.server.reservation.com/">
            <soapenv:Header/>
            <soapenv:Body>
                <soap:createReservation>
                    <userId>${userId}</userId>
                    <roomId>${roomId}</roomId>
                    <title>${title}</title>
                    <date>${date}</date>
                    <startTime>${startTime}</startTime>
                    <endTime>${endTime}</endTime>
                    <notes>${notes || ''}</notes>
                </soap:createReservation>
            </soapenv:Body>
        </soapenv:Envelope>`;

        try {
            const response = await fetch(`${API_CONFIG.SOAP_BASE_URL}/reservation`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'text/xml;charset=UTF-8',
                    'SOAPAction': ''
                },
                body: soapRequest
            });

            const text = await response.text();
            return this.parseReservationResponse(text);
        } catch (error) {
            console.error('SOAP createReservation error:', error);
            throw error;
        }
    },

    async cancelReservation(reservationId, userId) {
        const soapRequest = `<?xml version="1.0" encoding="UTF-8"?>
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                          xmlns:soap="http://soap.server.reservation.com/">
            <soapenv:Header/>
            <soapenv:Body>
                <soap:cancelReservation>
                    <reservationId>${reservationId}</reservationId>
                    <userId>${userId}</userId>
                </soap:cancelReservation>
            </soapenv:Body>
        </soapenv:Envelope>`;

        try {
            const response = await fetch(`${API_CONFIG.SOAP_BASE_URL}/reservation`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'text/xml;charset=UTF-8',
                    'SOAPAction': ''
                },
                body: soapRequest
            });

            const text = await response.text();
            return this.parseBasicResponse(text);
        } catch (error) {
            console.error('SOAP cancelReservation error:', error);
            throw error;
        }
    },

    async getUserReservations(userId) {
        const soapRequest = `<?xml version="1.0" encoding="UTF-8"?>
        <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                          xmlns:soap="http://soap.server.reservation.com/">
            <soapenv:Header/>
            <soapenv:Body>
                <soap:getUserReservations>
                    <userId>${userId}</userId>
                </soap:getUserReservations>
            </soapenv:Body>
        </soapenv:Envelope>`;

        try {
            const response = await fetch(`${API_CONFIG.SOAP_BASE_URL}/reservation`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'text/xml;charset=UTF-8',
                    'SOAPAction': ''
                },
                body: soapRequest
            });

            const text = await response.text();
            return this.parseReservationsListResponse(text);
        } catch (error) {
            console.error('SOAP getUserReservations error:', error);
            throw error;
        }
    },

    parseBasicResponse(xmlText) {
        const parser = new DOMParser();
        const xmlDoc = parser.parseFromString(xmlText, 'text/xml');

        const success = xmlDoc.getElementsByTagName('success')[0]?.textContent === 'true';
        const message = xmlDoc.getElementsByTagName('message')[0]?.textContent || '';

        return { success, message };
    },

    parseReservationResponse(xmlText) {
        const parser = new DOMParser();
        const xmlDoc = parser.parseFromString(xmlText, 'text/xml');

        const success = xmlDoc.getElementsByTagName('success')[0]?.textContent === 'true';
        const message = xmlDoc.getElementsByTagName('message')[0]?.textContent || '';

        // Parse suggested time slots if available
        const suggestedSlots = [];
        const slotsElements = xmlDoc.getElementsByTagName('suggestedTimeSlots');
        for (let i = 0; i < slotsElements.length; i++) {
            suggestedSlots.push(slotsElements[i].textContent);
        }

        return { success, message, suggestedTimeSlots: suggestedSlots };
    },

    parseReservationsListResponse(xmlText) {
        const parser = new DOMParser();
        const xmlDoc = parser.parseFromString(xmlText, 'text/xml');

        const success = xmlDoc.getElementsByTagName('success')[0]?.textContent === 'true';
        const reservations = [];

        const resElements = xmlDoc.getElementsByTagName('reservations');
        for (let i = 0; i < resElements.length; i++) {
            const res = resElements[i];
            reservations.push({
                id: parseInt(res.getElementsByTagName('id')[0]?.textContent || '0'),
                userId: parseInt(res.getElementsByTagName('userId')[0]?.textContent || '0'),
                roomId: parseInt(res.getElementsByTagName('roomId')[0]?.textContent || '0'),
                roomName: res.getElementsByTagName('roomName')[0]?.textContent || '',
                title: res.getElementsByTagName('title')[0]?.textContent || '',
                reservationDate: res.getElementsByTagName('reservationDate')[0]?.textContent || '',
                startTime: res.getElementsByTagName('startTime')[0]?.textContent || '',
                endTime: res.getElementsByTagName('endTime')[0]?.textContent || '',
                status: res.getElementsByTagName('status')[0]?.textContent || 'ACTIVE'
            });
        }

        return { success, reservations };
    }
};
