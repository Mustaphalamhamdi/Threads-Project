#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generate 15-page PDF Report for Meeting Room Reservation System
Distributed Systems Project - ISMAGI 2025-2026
Author: Mustapha Lamhamdi Alaoui
"""

from fpdf import FPDF
from datetime import datetime
import os

class ReportPDF(FPDF):
    def __init__(self):
        super().__init__()
        self.set_auto_page_break(auto=True, margin=25)

    def header(self):
        if self.page_no() > 1:
            self.set_font('Helvetica', 'I', 9)
            self.set_text_color(100, 100, 100)
            self.cell(100, 10, 'Systeme de Reservation de Salles - ISMAGI 2025-2026', 0, 0, 'L')
            self.cell(90, 10, f'Page {self.page_no()}', 0, 1, 'R')
            self.ln(5)
            self.set_x(10)  # Reset X position to left margin

    def footer(self):
        self.set_y(-15)
        self.set_font('Helvetica', 'I', 8)
        self.set_text_color(100, 100, 100)
        self.cell(0, 10, 'Distributed Systems - Annee Universitaire 2025-2026', 0, 0, 'C')

    def chapter_title(self, title):
        self.set_x(10)  # Ensure we're at left margin
        self.set_font('Helvetica', 'B', 16)
        self.set_text_color(0, 102, 204)
        self.cell(190, 10, title, 0, 1, 'L')
        self.ln(5)

    def section_title(self, title):
        self.set_x(10)  # Ensure we're at left margin
        self.set_font('Helvetica', 'B', 13)
        self.set_text_color(51, 51, 51)
        self.cell(190, 8, title, 0, 1, 'L')
        self.ln(3)

    def subsection_title(self, title):
        self.set_x(10)  # Ensure we're at left margin
        self.set_font('Helvetica', 'B', 11)
        self.set_text_color(80, 80, 80)
        self.cell(190, 7, title, 0, 1, 'L')
        self.ln(2)

    def body_text(self, text):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)  # Ensure we're at left margin
        self.multi_cell(190, 6, text)
        self.ln(3)

    def bullet_point(self, text):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)  # Ensure we're at left margin
        self.multi_cell(190, 6, f"  - {text}")

    def code_block(self, code):
        self.set_font('Courier', '', 9)
        self.set_fill_color(245, 245, 245)
        self.set_text_color(0, 0, 0)
        self.set_x(10)  # Ensure we're at left margin
        self.multi_cell(190, 5, code, 0, 'L', True)
        self.ln(3)

    def add_table(self, headers, data, col_widths=None):
        if col_widths is None:
            col_widths = [190 // len(headers)] * len(headers)

        # Header
        self.set_x(10)  # Ensure we're at left margin
        self.set_font('Helvetica', 'B', 10)
        self.set_fill_color(0, 102, 204)
        self.set_text_color(255, 255, 255)
        for i, header in enumerate(headers):
            self.cell(col_widths[i], 8, header, 1, 0, 'C', True)
        self.ln()

        # Data
        self.set_font('Helvetica', '', 10)
        self.set_text_color(0, 0, 0)
        fill = False
        for row in data:
            self.set_x(10)  # Ensure we're at left margin
            if fill:
                self.set_fill_color(240, 240, 240)
            else:
                self.set_fill_color(255, 255, 255)
            for i, cell in enumerate(row):
                self.cell(col_widths[i], 7, str(cell), 1, 0, 'C', True)
            self.ln()
            fill = not fill
        self.ln(5)
        self.set_x(10)  # Reset X position


def generate_report():
    pdf = ReportPDF()
    pdf.set_title('Systeme de Reservation de Salles de Reunion')
    pdf.set_author('Mustapha Lamhamdi Alaoui')

    # ==================== PAGE 1: COVER PAGE ====================
    pdf.add_page()
    pdf.set_font('Helvetica', 'B', 12)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 10, 'ISMAGI - Institut Superieur du Management et de Gestion Informatique', 0, 1, 'C')
    pdf.cell(0, 8, 'Rabat, Maroc', 0, 1, 'C')
    pdf.ln(20)

    pdf.set_font('Helvetica', 'B', 10)
    pdf.set_text_color(0, 102, 204)
    pdf.cell(0, 8, 'Distributed Systems', 0, 1, 'C')
    pdf.cell(0, 8, 'Annee Universitaire 2025-2026', 0, 1, 'C')
    pdf.ln(30)

    pdf.set_font('Helvetica', 'B', 24)
    pdf.set_text_color(0, 51, 102)
    pdf.multi_cell(0, 12, 'Systeme Distribue de Gestion\nde Reservation de Salles de Reunion', 0, 'C')
    pdf.ln(15)

    pdf.set_font('Helvetica', 'I', 14)
    pdf.set_text_color(80, 80, 80)
    pdf.cell(0, 10, 'Mini-Projet', 0, 1, 'C')
    pdf.ln(40)

    pdf.set_font('Helvetica', 'B', 12)
    pdf.set_text_color(0, 0, 0)
    pdf.cell(0, 8, 'Realise par:', 0, 1, 'C')
    pdf.set_font('Helvetica', '', 12)
    pdf.cell(0, 8, 'Mustapha Lamhamdi Alaoui', 0, 1, 'C')
    pdf.ln(20)

    pdf.set_font('Helvetica', '', 11)
    pdf.cell(0, 8, f'Date: {datetime.now().strftime("%d/%m/%Y")}', 0, 1, 'C')

    # ==================== PAGE 2: TABLE OF CONTENTS ====================
    pdf.add_page()
    pdf.chapter_title('Sommaire')
    pdf.ln(10)

    toc_items = [
        ('1. Introduction', 3),
        ('   1.1 Contexte du projet', 3),
        ('   1.2 Objectifs', 3),
        ('   1.3 Technologies utilisees', 4),
        ('2. Architecture du Systeme', 5),
        ('   2.1 Architecture globale', 5),
        ('   2.2 Structure des modules', 6),
        ('   2.3 Schema de la base de donnees', 7),
        ('3. Implementation des Services', 8),
        ('   3.1 Services JAX-WS (SOAP)', 8),
        ('   3.2 Services JAX-RS (REST)', 9),
        ('   3.3 Service RMI', 10),
        ('   3.4 Sockets TCP', 10),
        ('4. Gestion des Conflits', 11),
        ('   4.1 Detection des conflits', 11),
        ('   4.2 Suggestion de creneaux', 12),
        ('5. Interface Utilisateur', 13),
        ('   5.1 Interface de connexion', 13),
        ('   5.2 Tableau de bord', 13),
        ('   5.3 Panel administrateur', 14),
        ('6. Conclusion', 15),
        ('   6.1 Bilan du projet', 15),
        ('   6.2 Perspectives', 15),
    ]

    pdf.set_font('Helvetica', '', 11)
    for item, page in toc_items:
        pdf.cell(160, 7, item, 0, 0, 'L')
        pdf.cell(30, 7, str(page), 0, 1, 'R')

    # ==================== PAGES 3-4: INTRODUCTION ====================
    pdf.add_page()
    pdf.chapter_title('1. Introduction')

    pdf.section_title('1.1 Contexte du projet')
    pdf.body_text(
        "La gestion des ressources au sein des entreprises modernes, notamment les salles de reunion, "
        "est un defi important, surtout dans un environnement ou les espaces sont partages et limites. "
        "Gerer efficacement les horaires, eviter les conflits de reservation et offrir une interface "
        "simple et intuitive pour l'ensemble des utilisateurs sont des priorites."
    )
    pdf.body_text(
        "Ce projet propose de developper un systeme de reservation de salles de reunion distribue, "
        "permettant aux utilisateurs d'acceder a une plateforme centralisee pour consulter les "
        "disponibilites des salles et effectuer des reservations, tout en garantissant une gestion "
        "optimisee des ressources."
    )

    pdf.section_title('1.2 Objectifs')
    pdf.body_text("L'objectif principal de ce projet est de creer une solution de reservation de salles "
                  "de reunion distribuee avec les fonctionnalites suivantes :")
    pdf.bullet_point("Une interface utilisateur pour effectuer des reservations et consulter les disponibilites")
    pdf.bullet_point("Des services Web (JAX-RS pour REST et JAX-WS pour SOAP) pour la communication client-serveur")
    pdf.bullet_point("Des services en temps reel pour synchroniser les reservations et gerer les conflits")
    pdf.bullet_point("Un tableau de bord d'administration pour gerer les salles et les utilisateurs")
    pdf.bullet_point("Une base de donnees centrale pour stocker les informations")
    pdf.ln(5)

    pdf.section_title('1.3 Technologies utilisees')

    tech_data = [
        ['Technologie', 'Role', 'Port'],
        ['JAX-WS (SOAP)', 'Gestion utilisateurs, reservations complexes', '8080'],
        ['JAX-RS (REST)', 'API legere, CRUD operations', '8081'],
        ['RMI', 'Appels distants serveur', '1099'],
        ['Sockets TCP', 'Notifications temps reel', '9000'],
        ['MySQL', 'Base de donnees relationnelle', '3306'],
        ['Jersey/Grizzly', 'Serveur HTTP REST', '8081'],
    ]
    pdf.add_table(tech_data[0], tech_data[1:], [60, 90, 40])

    # ==================== PAGES 5-7: ARCHITECTURE ====================
    pdf.add_page()
    pdf.chapter_title('2. Architecture du Systeme')

    pdf.section_title('2.1 Architecture globale')
    pdf.body_text(
        "Le systeme est concu selon une architecture client-serveur distribuee. Le serveur centralise "
        "toutes les operations metier et expose plusieurs interfaces de communication pour permettre "
        "aux clients d'interagir avec le systeme de differentes manieres."
    )

    pdf.set_font('Courier', '', 9)
    pdf.set_fill_color(245, 245, 245)
    architecture_diagram = """
    +------------------+       +----------------------------------+
    |   Client Web     |       |           SERVEUR                |
    |   (Browser)      |       |                                  |
    |                  |  HTTP |  +---------------------------+   |
    |  - HTML/CSS/JS   |<----->|  | REST API (JAX-RS)        |   |
    |  - Dashboard     |  8081 |  | - /api/rooms             |   |
    |  - Admin Panel   |       |  | - /api/reservations      |   |
    +------------------+       |  | - /api/auth              |   |
                               |  +---------------------------+   |
    +------------------+       |                                  |
    |  Client Desktop  |  SOAP |  +---------------------------+   |
    |  (Java Swing)    |<----->|  | SOAP Services (JAX-WS)   |   |
    |                  |  8080 |  | - UserService            |   |
    |  - ServiceConn.  |       |  | - ReservationService     |   |
    +------------------+       |  +---------------------------+   |
                               |                                  |
    +------------------+  RMI  |  +---------------------------+   |
    |  Client RMI      |<----->|  | RMI Registry             |   |
    |                  |  1099 |  | - ReservationRMI         |   |
    +------------------+       |  +---------------------------+   |
                               |                                  |
                          TCP  |  +---------------------------+   |
           <------------------>|  | Notification Server      |   |
                          9000 |  | - Real-time updates      |   |
                               |  +---------------------------+   |
                               |                                  |
                               |  +---------------------------+   |
                               |  | MySQL Database           |   |
                               |  | - users, rooms           |   |
                               |  | - reservations           |   |
                               |  +---------------------------+   |
                               +----------------------------------+
    """
    pdf.multi_cell(0, 4, architecture_diagram, 0, 'L', True)
    pdf.ln(5)

    pdf.add_page()
    pdf.section_title('2.2 Structure des modules')
    pdf.body_text("Le projet est organise en modules Maven pour une meilleure separation des responsabilites :")

    pdf.subsection_title("Module Common")
    pdf.body_text("Contient les classes partagees entre le client et le serveur :")
    pdf.bullet_point("Model classes: User, Room, Reservation, RoomType, UserRole")
    pdf.bullet_point("DTO classes: ApiResponse, ReservationRequest, AvailabilityResponse")
    pdf.bullet_point("RMI Interface: ReservationRMI")

    pdf.subsection_title("Module Server")
    pdf.body_text("Contient toute la logique metier et les services :")
    pdf.bullet_point("DAO Layer: UserDAO, RoomDAO, ReservationDAO")
    pdf.bullet_point("Service Layer: ReservationService (avec gestion des conflits)")
    pdf.bullet_point("REST Resources: RoomResource, ReservationResource, AuthResource")
    pdf.bullet_point("SOAP Services: UserSOAPService, ReservationSOAPService")
    pdf.bullet_point("RMI Implementation: ReservationRMIImpl")
    pdf.bullet_point("Socket Server: NotificationServer")

    pdf.subsection_title("Module Client")
    pdf.body_text("Interface utilisateur desktop (Swing) et connecteurs de services.")

    pdf.subsection_title("Module Web")
    pdf.body_text("Interface web moderne avec HTML5, CSS3 et JavaScript vanilla.")

    pdf.add_page()
    pdf.section_title('2.3 Schema de la base de donnees')
    pdf.body_text("La base de donnees MySQL contient trois tables principales :")

    pdf.subsection_title("Table: users")
    users_schema = [
        ['Colonne', 'Type', 'Description'],
        ['id', 'INT PK AUTO', 'Identifiant unique'],
        ['username', 'VARCHAR(50)', 'Nom utilisateur unique'],
        ['password', 'VARCHAR(255)', 'Mot de passe'],
        ['email', 'VARCHAR(100)', 'Adresse email'],
        ['full_name', 'VARCHAR(100)', 'Nom complet'],
        ['role', 'ENUM', 'USER ou ADMIN'],
    ]
    pdf.add_table(users_schema[0], users_schema[1:], [40, 50, 100])

    pdf.subsection_title("Table: rooms")
    rooms_schema = [
        ['Colonne', 'Type', 'Description'],
        ['id', 'INT PK AUTO', 'Identifiant unique'],
        ['name', 'VARCHAR(100)', 'Nom de la salle'],
        ['room_type', 'ENUM', 'SMALL, MEDIUM, LARGE'],
        ['capacity', 'INT', 'Capacite (personnes)'],
        ['has_whiteboard', 'BOOLEAN', 'Tableau blanc'],
        ['has_projector', 'BOOLEAN', 'Projecteur'],
        ['has_video_conf', 'BOOLEAN', 'Videoconference'],
    ]
    pdf.add_table(rooms_schema[0], rooms_schema[1:], [45, 45, 100])

    pdf.subsection_title("Table: reservations")
    res_schema = [
        ['Colonne', 'Type', 'Description'],
        ['id', 'INT PK AUTO', 'Identifiant unique'],
        ['user_id', 'INT FK', 'Reference utilisateur'],
        ['room_id', 'INT FK', 'Reference salle'],
        ['reservation_date', 'DATE', 'Date de reservation'],
        ['start_time', 'TIME', 'Heure de debut'],
        ['end_time', 'TIME', 'Heure de fin'],
        ['status', 'ENUM', 'ACTIVE, CANCELLED'],
    ]
    pdf.add_table(res_schema[0], res_schema[1:], [50, 40, 100])

    # ==================== PAGES 8-10: SERVICES ====================
    pdf.add_page()
    pdf.chapter_title('3. Implementation des Services')

    pdf.section_title('3.1 Services JAX-WS (SOAP)')
    pdf.body_text(
        "Les services SOAP sont utilises pour les operations complexes necessitant une structure "
        "de message formelle. Ils sont exposes sur le port 8080."
    )

    pdf.subsection_title("UserSOAPService")
    pdf.body_text("Gestion complete des utilisateurs :")
    pdf.bullet_point("authenticateUser(username, password) - Authentification")
    pdf.bullet_point("registerUser(username, password, email, fullName) - Inscription")
    pdf.bullet_point("getUserProfile(userId) - Consultation du profil")
    pdf.bullet_point("updateProfile(userId, email, fullName, password) - Mise a jour")

    pdf.subsection_title("ReservationSOAPService")
    pdf.body_text("Operations de reservation avec gestion des conflits :")
    pdf.bullet_point("createReservation(...) - Creation avec verification de disponibilite")
    pdf.bullet_point("cancelReservation(reservationId, userId) - Annulation")
    pdf.bullet_point("getUserReservations(userId) - Liste des reservations")

    pdf.body_text("Exemple de requete SOAP :")
    soap_example = """<?xml version="1.0" encoding="UTF-8"?>
<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://soap.server.reservation.com/">
    <soapenv:Body>
        <soap:authenticateUser>
            <username>admin</username>
            <password>admin123</password>
        </soap:authenticateUser>
    </soapenv:Body>
</soapenv:Envelope>"""
    pdf.code_block(soap_example)

    pdf.add_page()
    pdf.section_title('3.2 Services JAX-RS (REST)')
    pdf.body_text(
        "Les services REST fournissent une API legere et moderne pour les operations CRUD. "
        "Ils sont exposes sur le port 8081 avec le prefixe /api."
    )

    rest_endpoints = [
        ['Methode', 'Endpoint', 'Description'],
        ['GET', '/api/rooms', 'Liste toutes les salles'],
        ['GET', '/api/rooms/{id}', 'Details d\'une salle'],
        ['POST', '/api/rooms', 'Creer une salle (admin)'],
        ['PUT', '/api/rooms/{id}', 'Modifier une salle (admin)'],
        ['DELETE', '/api/rooms/{id}', 'Supprimer une salle (admin)'],
        ['GET', '/api/reservations', 'Reservations utilisateur'],
        ['POST', '/api/reservations', 'Creer une reservation'],
        ['PUT', '/api/reservations/{id}', 'Modifier une reservation'],
        ['DELETE', '/api/reservations/{id}', 'Annuler une reservation'],
        ['POST', '/api/auth/login', 'Authentification'],
        ['POST', '/api/auth/register', 'Inscription'],
    ]
    pdf.add_table(rest_endpoints[0], rest_endpoints[1:], [30, 70, 90])

    pdf.body_text("Exemple de reponse JSON :")
    json_example = """{
    "success": true,
    "message": "Success",
    "data": {
        "id": 1,
        "name": "Salle A101",
        "roomType": "SMALL",
        "capacity": 4,
        "hasWhiteboard": true,
        "hasProjector": true
    }
}"""
    pdf.code_block(json_example)

    pdf.add_page()
    pdf.section_title('3.3 Service RMI')
    pdf.body_text(
        "Le service RMI (Remote Method Invocation) permet aux clients Java d'invoquer directement "
        "des methodes sur le serveur. Le registre RMI est expose sur le port 1099."
    )

    pdf.body_text("Interface ReservationRMI :")
    rmi_code = """public interface ReservationRMI extends Remote {
    ReservationResult createReservation(int userId, int roomId,
        String title, String date, String startTime,
        String endTime, String notes) throws RemoteException;

    boolean cancelReservation(int reservationId, int userId)
        throws RemoteException;

    List<Room> getAvailableRooms(String date, String startTime,
        String endTime) throws RemoteException;

    AvailabilityResult checkAvailability(int roomId, String date,
        String startTime, String endTime) throws RemoteException;
}"""
    pdf.code_block(rmi_code)

    pdf.section_title('3.4 Sockets TCP - Notifications Temps Reel')
    pdf.body_text(
        "Le serveur de notifications utilise des sockets TCP sur le port 9000 pour envoyer "
        "des mises a jour en temps reel aux clients connectes."
    )

    pdf.body_text("Types de notifications :")
    pdf.bullet_point("ROOM_BOOKED - Une salle vient d'etre reservee")
    pdf.bullet_point("RESERVATION_CANCELLED - Une reservation a ete annulee")
    pdf.bullet_point("ROOM_UPDATED - Les informations d'une salle ont change")

    pdf.body_text("Format des messages JSON :")
    notif_example = """{
    "type": "ROOM_BOOKED",
    "roomId": 1,
    "roomName": "Salle A101",
    "message": "Room 'Salle A101' has been booked for 2026-01-20 09:00-10:00",
    "timestamp": "2026-01-17T18:56:33"
}"""
    pdf.code_block(notif_example)

    # ==================== PAGES 11-12: CONFLICT MANAGEMENT ====================
    pdf.add_page()
    pdf.chapter_title('4. Gestion des Conflits')

    pdf.section_title('4.1 Detection des conflits')
    pdf.body_text(
        "La gestion des conflits est un aspect critique du systeme. Lorsqu'un utilisateur tente "
        "de reserver une salle, le systeme verifie automatiquement si le creneau demande est disponible."
    )

    pdf.body_text("Algorithme de verification :")
    conflict_algo = """public boolean hasConflict(int roomId, Date date,
                          Time startTime, Time endTime) {
    String sql = "SELECT COUNT(*) FROM reservations " +
                 "WHERE room_id = ? AND reservation_date = ? " +
                 "AND status = 'ACTIVE' " +
                 "AND ((start_time < ? AND end_time > ?) " +  // Overlap
                 "OR (start_time >= ? AND start_time < ?))";  // Inside

    // Execute query and return true if count > 0
}"""
    pdf.code_block(conflict_algo)

    pdf.body_text("Cas de conflit detectes :")
    pdf.bullet_point("Chevauchement partiel : La nouvelle reservation chevauche une existante")
    pdf.bullet_point("Inclusion complete : La nouvelle reservation est incluse dans une existante")
    pdf.bullet_point("Englobement : La nouvelle reservation englobe une existante")

    pdf.add_page()
    pdf.section_title('4.2 Suggestion de creneaux alternatifs')
    pdf.body_text(
        "Lorsqu'un conflit est detecte, le systeme propose automatiquement des creneaux "
        "alternatifs disponibles pour la meme salle le meme jour."
    )

    pdf.body_text("Algorithme de suggestion :")
    suggest_algo = """public List<String> suggestAlternativeSlots(int roomId, Date date) {
    List<String> suggestions = new ArrayList<>();
    List<Reservation> existing = getReservationsForDay(roomId, date);

    // Sort by start time
    existing.sort((a, b) -> a.getStartTime().compareTo(b.getStartTime()));

    Time dayStart = Time.valueOf("08:00:00");
    Time dayEnd = Time.valueOf("18:00:00");

    Time currentStart = dayStart;
    for (Reservation res : existing) {
        if (currentStart.before(res.getStartTime())) {
            // Found a gap
            suggestions.add(formatSlot(currentStart, res.getStartTime()));
        }
        currentStart = res.getEndTime();
    }

    // Check end of day
    if (currentStart.before(dayEnd)) {
        suggestions.add(formatSlot(currentStart, dayEnd));
    }

    return suggestions;
}"""
    pdf.code_block(suggest_algo)

    pdf.body_text("Reponse en cas de conflit :")
    conflict_response = """{
    "success": false,
    "message": "Conflict: Room is already booked for this time slot",
    "suggestedTimeSlots": [
        "08:00 - 09:00",
        "11:00 - 12:00",
        "14:00 - 18:00"
    ]
}"""
    pdf.code_block(conflict_response)

    # ==================== PAGES 13-14: USER INTERFACE ====================
    pdf.add_page()
    pdf.chapter_title('5. Interface Utilisateur')

    pdf.section_title('5.1 Interface de connexion')
    pdf.body_text(
        "L'interface de connexion permet aux utilisateurs de s'authentifier ou de creer "
        "un nouveau compte. Elle utilise l'API REST /api/auth/login pour l'authentification."
    )

    pdf.body_text("Fonctionnalites :")
    pdf.bullet_point("Formulaire de connexion avec validation")
    pdf.bullet_point("Option d'inscription pour nouveaux utilisateurs")
    pdf.bullet_point("Affichage des identifiants de demonstration")
    pdf.bullet_point("Gestion des erreurs d'authentification")

    pdf.ln(5)
    pdf.set_font('Helvetica', 'I', 10)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 10, '[Capture d\'ecran: Page de connexion - screenshots/login.png]', 0, 1, 'C')
    pdf.ln(10)

    pdf.section_title('5.2 Tableau de bord utilisateur')
    pdf.body_text(
        "Le tableau de bord offre une vue complete des fonctionnalites disponibles "
        "pour les utilisateurs reguliers."
    )

    pdf.subsection_title("Onglet 'Parcourir les salles'")
    pdf.bullet_point("Affichage de toutes les salles disponibles en cartes")
    pdf.bullet_point("Filtrage par type de salle (SMALL, MEDIUM, LARGE)")
    pdf.bullet_point("Details des equipements pour chaque salle")
    pdf.bullet_point("Bouton 'Reserver' pour acces rapide")

    pdf.subsection_title("Onglet 'Nouvelle reservation'")
    pdf.bullet_point("Selection de la salle dans une liste deroulante")
    pdf.bullet_point("Choix de la date (calendrier)")
    pdf.bullet_point("Selection des heures de debut et fin")
    pdf.bullet_point("Verification de disponibilite avant soumission")

    pdf.subsection_title("Onglet 'Mes reservations'")
    pdf.bullet_point("Liste de toutes les reservations de l'utilisateur")
    pdf.bullet_point("Statut de chaque reservation (ACTIVE, CANCELLED)")
    pdf.bullet_point("Options de modification et d'annulation")

    pdf.add_page()
    pdf.section_title('5.3 Panel administrateur')
    pdf.body_text(
        "Les administrateurs ont acces a des fonctionnalites supplementaires pour "
        "gerer l'ensemble du systeme."
    )

    pdf.subsection_title("Gestion des salles")
    pdf.bullet_point("Ajout de nouvelles salles avec tous les parametres")
    pdf.bullet_point("Modification des salles existantes")
    pdf.bullet_point("Suppression (desactivation) de salles")
    pdf.bullet_point("Configuration des equipements")

    pdf.subsection_title("Gestion des reservations")
    pdf.bullet_point("Vue de toutes les reservations du systeme")
    pdf.bullet_point("Possibilite d'annuler n'importe quelle reservation")
    pdf.bullet_point("Filtrage et recherche avancee")

    pdf.subsection_title("Statistiques")
    pdf.bullet_point("Nombre total de salles par type")
    pdf.bullet_point("Nombre de reservations actives")
    pdf.bullet_point("Taux d'utilisation des salles")

    pdf.ln(5)
    pdf.set_font('Helvetica', 'I', 10)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 10, '[Capture d\'ecran: Panel administrateur - screenshots/admin.png]', 0, 1, 'C')

    # ==================== PAGE 15: CONCLUSION ====================
    pdf.add_page()
    pdf.chapter_title('6. Conclusion')

    pdf.section_title('6.1 Bilan du projet')
    pdf.body_text(
        "Ce projet a permis de developper un systeme complet de reservation de salles de reunion "
        "utilisant plusieurs technologies de systemes distribues. Les objectifs principaux ont "
        "ete atteints :"
    )

    pdf.bullet_point("Implementation reussie des 4 technologies requises (SOAP, REST, RMI, Sockets)")
    pdf.bullet_point("Interface web fonctionnelle et intuitive")
    pdf.bullet_point("Gestion robuste des conflits de reservation")
    pdf.bullet_point("Notifications en temps reel")
    pdf.bullet_point("Separation claire des roles utilisateur et administrateur")
    pdf.bullet_point("Base de donnees relationnelle bien structuree")

    pdf.ln(5)
    pdf.body_text(
        "Le systeme repond aux exigences du cahier des charges en fournissant une solution "
        "distribuee complete pour la gestion des reservations de salles de reunion."
    )

    pdf.section_title('6.2 Perspectives d\'amelioration')
    pdf.body_text("Plusieurs ameliorations pourraient etre apportees dans des versions futures :")

    pdf.bullet_point("Authentification securisee avec JWT tokens")
    pdf.bullet_point("Integration avec des calendriers externes (Google Calendar, Outlook)")
    pdf.bullet_point("Application mobile native")
    pdf.bullet_point("Systeme de rappels par email avant les reunions")
    pdf.bullet_point("Tableaux de bord analytiques avances")
    pdf.bullet_point("Support multi-sites pour les grandes entreprises")

    pdf.ln(10)
    pdf.section_title('References')
    pdf.bullet_point("Oracle JAX-WS Documentation")
    pdf.bullet_point("Jersey JAX-RS User Guide")
    pdf.bullet_point("Java RMI Tutorial")
    pdf.bullet_point("MySQL Documentation")

    # Save PDF
    output_path = os.path.join(os.path.dirname(__file__), 'Rapport_Projet_Reservation.pdf')
    pdf.output(output_path)
    print(f"Report generated successfully: {output_path}")
    return output_path


if __name__ == '__main__':
    generate_report()
