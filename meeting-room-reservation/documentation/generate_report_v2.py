#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generate Enhanced 15-page PDF Report with Illustrations
Meeting Room Reservation System - Distributed Systems Project
ISMAGI 2025-2026

Authors: Mustapha Lamhamdi Alaoui, Oussama Agourari
Class: CI2 G3
"""

from fpdf import FPDF
from fpdf.enums import XPos, YPos
from datetime import datetime
import os

# Paths
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
IMAGES_DIR = os.path.join(SCRIPT_DIR, "images")
OUTPUT_FILE = os.path.join(SCRIPT_DIR, "Rapport_Projet_Reservation_v2.pdf")


class ReportPDF(FPDF):
    def __init__(self):
        super().__init__()
        self.set_auto_page_break(auto=True, margin=25)

    def header(self):
        if self.page_no() > 1:
            self.set_font('Helvetica', 'I', 9)
            self.set_text_color(100, 100, 100)
            self.set_x(10)
            self.cell(100, 10, 'Systeme de Reservation de Salles - ISMAGI 2025-2026')
            self.cell(90, 10, f'Page {self.page_no()}', align='R')
            self.ln(10)
            self.set_x(10)

    def footer(self):
        self.set_y(-15)
        self.set_font('Helvetica', 'I', 8)
        self.set_text_color(100, 100, 100)
        self.cell(0, 10, 'Mustapha Lamhamdi Alaoui & Oussama Agourari - CI2 G3', align='C')

    def chapter_title(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 16)
        self.set_text_color(0, 102, 204)
        self.cell(190, 10, title)
        self.ln(15)

    def section_title(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 13)
        self.set_text_color(51, 51, 51)
        self.cell(190, 8, title)
        self.ln(10)

    def subsection_title(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 11)
        self.set_text_color(80, 80, 80)
        self.cell(190, 7, title)
        self.ln(8)

    def body_text(self, text):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 6, text)
        self.ln(3)

    def bullet_point(self, text):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 6, f"  - {text}")

    def code_block(self, code):
        self.set_font('Courier', '', 9)
        self.set_fill_color(245, 245, 245)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 5, code, fill=True)
        self.ln(3)

    def add_image(self, image_name, width=170, caption=None):
        """Add an image with optional caption"""
        image_path = os.path.join(IMAGES_DIR, image_name)
        if os.path.exists(image_path):
            # Center the image
            x = (210 - width) / 2
            self.set_x(x)
            self.image(image_path, w=width)
            self.ln(5)
            if caption:
                self.set_font('Helvetica', 'I', 9)
                self.set_text_color(100, 100, 100)
                self.set_x(10)
                self.cell(190, 5, caption, align='C')
                self.ln(8)
        else:
            self.set_font('Helvetica', 'I', 10)
            self.set_text_color(200, 0, 0)
            self.set_x(10)
            self.cell(190, 10, f'[Image non trouvee: {image_name}]', align='C')
            self.ln(5)

    def add_table(self, headers, data, col_widths=None):
        if col_widths is None:
            col_widths = [190 // len(headers)] * len(headers)

        # Header
        self.set_x(10)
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
            self.set_x(10)
            if fill:
                self.set_fill_color(240, 240, 240)
            else:
                self.set_fill_color(255, 255, 255)
            for i, cell in enumerate(row):
                self.cell(col_widths[i], 7, str(cell), 1, 0, 'C', True)
            self.ln()
            fill = not fill
        self.ln(5)
        self.set_x(10)


def generate_report():
    pdf = ReportPDF()
    pdf.set_title('Systeme de Reservation de Salles de Reunion')
    pdf.set_author('Mustapha Lamhamdi Alaoui, Oussama Agourari')

    # ==================== PAGE 1: COVER PAGE ====================
    pdf.add_page()

    # School name
    pdf.set_font('Helvetica', 'B', 14)
    pdf.set_text_color(0, 102, 204)
    pdf.cell(0, 10, 'ISMAGI - Institut Superieur du Management', align='C')
    pdf.ln(8)
    pdf.cell(0, 8, 'et de Gestion Informatique', align='C')
    pdf.ln(8)
    pdf.set_font('Helvetica', '', 12)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 8, 'Rabat, Maroc', align='C')
    pdf.ln(15)

    # Line separator
    pdf.set_draw_color(0, 102, 204)
    pdf.set_line_width(0.5)
    pdf.line(30, pdf.get_y(), 180, pdf.get_y())
    pdf.ln(10)

    # Course info
    pdf.set_font('Helvetica', '', 12)
    pdf.set_text_color(80, 80, 80)
    pdf.cell(0, 8, 'Module: Systemes Distribues', align='C')
    pdf.ln(8)
    pdf.cell(0, 8, 'Annee Universitaire 2025-2026', align='C')
    pdf.ln(20)

    # Project type
    pdf.set_font('Helvetica', 'B', 14)
    pdf.set_text_color(0, 102, 204)
    pdf.cell(0, 10, 'MINI-PROJET', align='C')
    pdf.ln(15)

    # Title box
    pdf.set_fill_color(0, 102, 204)
    pdf.set_text_color(255, 255, 255)
    pdf.set_font('Helvetica', 'B', 18)
    pdf.set_x(20)
    pdf.cell(170, 15, 'Systeme Distribue de Gestion', 0, 1, 'C', True)
    pdf.set_x(20)
    pdf.cell(170, 15, 'de Reservation de Salles de Reunion', 0, 1, 'C', True)
    pdf.ln(20)

    # Authors
    pdf.set_text_color(0, 0, 0)
    pdf.set_font('Helvetica', 'B', 12)
    pdf.cell(0, 8, 'Realise par:', align='C')
    pdf.ln(10)
    pdf.set_font('Helvetica', '', 14)
    pdf.cell(0, 8, 'Mustapha Lamhamdi Alaoui', align='C')
    pdf.ln(8)
    pdf.cell(0, 8, 'Oussama Agourari', align='C')
    pdf.ln(15)

    # Class info
    pdf.set_font('Helvetica', 'B', 12)
    pdf.set_text_color(0, 102, 204)
    pdf.cell(0, 8, 'Classe: CI2 G3', align='C')
    pdf.ln(20)

    # Date
    pdf.set_font('Helvetica', '', 11)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 8, f'Date: {datetime.now().strftime("%d/%m/%Y")}', align='C')

    # ==================== PAGE 2: TABLE OF CONTENTS ====================
    pdf.add_page()
    pdf.chapter_title('Sommaire')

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
        ('   3.1 Services JAX-RS (REST)', 8),
        ('   3.2 Services JAX-WS (SOAP)', 9),
        ('   3.3 Service RMI', 9),
        ('   3.4 Notifications TCP Socket', 10),
        ('4. Gestion des Conflits', 11),
        ('   4.1 Detection des conflits', 11),
        ('   4.2 Algorithme de suggestion', 12),
        ('5. Interface Utilisateur', 13),
        ('   5.1 Interface Web', 13),
        ('   5.2 Fonctionnalites', 14),
        ('6. Conclusion', 15),
    ]

    pdf.set_font('Helvetica', '', 11)
    pdf.set_text_color(0, 0, 0)
    for item, page in toc_items:
        pdf.set_x(20)
        pdf.cell(150, 7, item)
        pdf.cell(20, 7, str(page), align='R')
        pdf.ln()

    # ==================== PAGES 3-4: INTRODUCTION ====================
    pdf.add_page()
    pdf.chapter_title('1. Introduction')

    pdf.section_title('1.1 Contexte du projet')
    pdf.body_text(
        "Dans le cadre de notre formation en systemes distribues a l'ISMAGI, nous avons realise "
        "un projet de developpement d'une application distribuee pour la gestion des reservations "
        "de salles de reunion. Ce projet met en pratique les concepts fondamentaux des systemes "
        "distribues : communication client-serveur, services web, appels de methodes distantes "
        "et synchronisation en temps reel."
    )
    pdf.body_text(
        "La gestion efficace des salles de reunion est un defi commun dans les entreprises modernes. "
        "Les conflits de reservation, le manque de visibilite sur les disponibilites et l'absence d'une "
        "interface utilisateur simple et intuitive sont des priorites a adresser."
    )

    pdf.section_title('1.2 Objectifs')
    pdf.body_text("L'objectif principal de ce projet est de creer une solution de reservation de salles "
                  "de reunion distribuee avec les fonctionnalites suivantes :")
    pdf.bullet_point("Une interface utilisateur web pour effectuer des reservations et consulter les disponibilites")
    pdf.bullet_point("Des services Web (JAX-RS pour REST et JAX-WS pour SOAP) pour la communication client-serveur")
    pdf.bullet_point("Des services RMI pour les appels de methodes distantes")
    pdf.bullet_point("Des notifications en temps reel via TCP Socket pour synchroniser les reservations")
    pdf.bullet_point("Un tableau de bord d'administration pour gerer les salles et les utilisateurs")
    pdf.bullet_point("Une base de donnees MySQL pour stocker les informations de maniere persistante")
    pdf.ln(5)

    pdf.section_title('1.3 Technologies utilisees')
    pdf.body_text("Voici un apercu des technologies utilisees dans ce projet :")
    pdf.ln(5)

    # Add technology stack image
    pdf.add_image('technology_stack.png', width=160, caption='Figure 1: Technologies utilisees dans le projet')

    tech_data = [
        ['Technologie', 'Role', 'Port'],
        ['JAX-WS (SOAP)', 'Gestion utilisateurs, reservations', '8080'],
        ['JAX-RS (REST)', 'API legere, CRUD operations', '8081'],
        ['RMI', 'Appels distants Java', '1099'],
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
        "Le systeme est concu selon une architecture client-serveur distribuee a trois niveaux. "
        "Le serveur centralise toutes les operations metier et expose plusieurs interfaces de communication "
        "pour permettre l'acces aux fonctionnalites depuis differents types de clients."
    )
    pdf.ln(5)

    # Add architecture diagram
    pdf.add_image('architecture_client_server.png', width=170, caption='Figure 2: Architecture Client-Serveur Distribuee')

    pdf.body_text(
        "L'architecture comprend trois couches principales :"
    )
    pdf.bullet_point("Couche Client: Interface web (HTML/CSS/JavaScript) et client desktop Java")
    pdf.bullet_point("Couche Serveur: Services REST, SOAP, RMI et logique metier")
    pdf.bullet_point("Couche Donnees: Base de donnees MySQL pour la persistance")

    pdf.add_page()
    pdf.section_title('2.2 Structure des modules')
    pdf.body_text(
        "Le projet est organise en plusieurs modules Maven pour une meilleure separation des responsabilites "
        "et une gestion simplifiee des dependances."
    )
    pdf.ln(5)

    # Add module structure diagram
    pdf.add_image('module_structure.png', width=150, caption='Figure 3: Structure des Modules Maven')

    pdf.body_text("Description des modules :")
    pdf.bullet_point("common: Contient les DTOs, modeles et interfaces RMI partages entre client et serveur")
    pdf.bullet_point("server: Implemente les services REST, SOAP, RMI et la logique metier")
    pdf.bullet_point("client: Client desktop Java utilisant RMI et les sockets")
    pdf.bullet_point("web: Interface web HTML/CSS/JavaScript")

    pdf.add_page()
    pdf.section_title('2.3 Schema de la base de donnees')
    pdf.body_text(
        "La base de donnees MySQL contient trois tables principales pour stocker les informations "
        "sur les utilisateurs, les salles et les reservations."
    )
    pdf.ln(5)

    # Add ER diagram
    pdf.add_image('er_diagram.png', width=170, caption='Figure 4: Diagramme Entite-Relation')

    pdf.body_text("Tables principales :")
    pdf.bullet_point("users: Stocke les informations des utilisateurs (id, username, password, email, role)")
    pdf.bullet_point("rooms: Stocke les informations des salles (id, nom, type, capacite, equipements)")
    pdf.bullet_point("reservations: Stocke les reservations (id, user_id, room_id, date, heures, statut)")

    # ==================== PAGES 8-10: SERVICES ====================
    pdf.add_page()
    pdf.chapter_title('3. Implementation des Services')

    pdf.body_text("Le serveur expose plusieurs types de services pour repondre aux differents besoins :")
    pdf.ln(5)

    # Add services communication diagram
    pdf.add_image('services_communication.png', width=170, caption='Figure 5: Communication entre les Services')

    pdf.section_title('3.1 Services JAX-RS (REST)')
    pdf.body_text(
        "Les services REST sont implementes avec JAX-RS (Jersey) et exposes sur le port 8081. "
        "Ils fournissent une API legere pour les operations CRUD sur les salles et les reservations."
    )

    pdf.subsection_title('Endpoints REST disponibles:')
    rest_endpoints = [
        ['Methode', 'Endpoint', 'Description'],
        ['GET', '/api/rooms', 'Liste toutes les salles'],
        ['GET', '/api/rooms/{id}', 'Details d\'une salle'],
        ['POST', '/api/rooms', 'Creer une salle (admin)'],
        ['GET', '/api/reservations', 'Reservations utilisateur'],
        ['POST', '/api/reservations', 'Creer une reservation'],
        ['DELETE', '/api/reservations/{id}', 'Annuler une reservation'],
    ]
    pdf.add_table(rest_endpoints[0], rest_endpoints[1:], [30, 70, 90])

    pdf.body_text("Exemple de code REST (RoomResource.java) :")
    pdf.code_block('''@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {
    @GET
    public Response getAllRooms() {
        List<Room> rooms = roomDAO.findAll();
        return Response.ok(ApiResponse.success(rooms)).build();
    }
}''')

    pdf.add_page()
    pdf.section_title('3.2 Services JAX-WS (SOAP)')
    pdf.body_text(
        "Les services SOAP sont implementes avec JAX-WS et exposes sur le port 8080. "
        "Ils sont utilises pour les operations plus complexes comme l'authentification."
    )

    pdf.body_text("Exemple de requete SOAP :")
    pdf.code_block('''<soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/"
                  xmlns:soap="http://soap.server.reservation.com/">
    <soapenv:Body>
        <soap:authenticateUser>
            <username>admin</username>
            <password>admin123</password>
        </soap:authenticateUser>
    </soapenv:Body>
</soapenv:Envelope>''')

    pdf.section_title('3.3 Service RMI')
    pdf.body_text(
        "Le service RMI permet aux clients Java d'appeler directement des methodes sur le serveur. "
        "Il est enregistre sur le port 1099 sous le nom 'ReservationService'."
    )

    pdf.code_block('''// Interface RMI
public interface ReservationRMI extends Remote {
    List<Room> getAllRooms() throws RemoteException;
    Reservation createReservation(Reservation r) throws RemoteException;
    boolean cancelReservation(int id) throws RemoteException;
}''')

    pdf.section_title('3.4 Notifications TCP Socket')
    pdf.body_text(
        "Le serveur de notifications TCP (port 9000) permet d'envoyer des messages en temps reel "
        "aux clients connectes lorsqu'une reservation est creee ou modifiee."
    )

    # Add sequence diagram
    pdf.add_image('reservation_sequence.png', width=160, caption='Figure 6: Sequence de Reservation')

    # ==================== PAGES 11-12: CONFLICT MANAGEMENT ====================
    pdf.add_page()
    pdf.chapter_title('4. Gestion des Conflits')

    pdf.section_title('4.1 Detection des conflits')
    pdf.body_text(
        "La detection des conflits est une fonctionnalite cruciale du systeme. Avant chaque reservation, "
        "le systeme verifie qu'il n'existe pas de reservation existante pour la meme salle "
        "avec un chevauchement de creneaux horaires."
    )
    pdf.ln(5)

    # Add conflict detection flowchart
    pdf.add_image('conflict_detection_flow.png', width=130, caption='Figure 7: Algorithme de Detection des Conflits')

    pdf.add_page()
    pdf.section_title('4.2 Algorithme de suggestion')
    pdf.body_text("Lorsqu'un conflit est detecte, le systeme propose des creneaux alternatifs :")

    pdf.code_block('''public List<TimeSlot> findAvailableSlots(int roomId, LocalDate date) {
    List<TimeSlot> slots = new ArrayList<>();
    LocalTime start = LocalTime.of(8, 0);
    LocalTime end = LocalTime.of(18, 0);

    while (start.isBefore(end)) {
        LocalTime slotEnd = start.plusHours(1);
        if (!hasConflict(roomId, date, start, slotEnd)) {
            slots.add(new TimeSlot(start, slotEnd));
        }
        start = slotEnd;
    }
    return slots;
}''')

    pdf.body_text("L'algorithme parcourt tous les creneaux d'une heure entre 8h et 18h et retourne "
                  "ceux qui sont disponibles pour la salle et la date demandees.")

    pdf.subsection_title('Verification SQL des conflits:')
    pdf.code_block('''SELECT COUNT(*) FROM reservations
WHERE room_id = ? AND reservation_date = ?
  AND status != 'CANCELLED'
  AND ((start_time < ? AND end_time > ?)
       OR (start_time < ? AND end_time > ?)
       OR (start_time >= ? AND end_time <= ?))''')

    # ==================== PAGES 13-14: USER INTERFACE ====================
    pdf.add_page()
    pdf.chapter_title('5. Interface Utilisateur')

    pdf.section_title('5.1 Interface Web')
    pdf.body_text(
        "L'interface web est developpee en HTML5, CSS3 et JavaScript vanilla. Elle communique "
        "avec le serveur via l'API REST et offre une experience utilisateur moderne et intuitive."
    )
    pdf.ln(5)

    # Add UI mockup
    pdf.add_image('ui_mockup.png', width=170, caption='Figure 8: Apercu de l\'Interface Utilisateur')

    pdf.body_text("Pages principales de l'interface :")
    pdf.bullet_point("Page de connexion (index.html): Authentification des utilisateurs")
    pdf.bullet_point("Tableau de bord (dashboard.html): Vue d'ensemble des reservations et statistiques")
    pdf.bullet_point("Gestion des salles (rooms.html): Liste et details des salles disponibles")
    pdf.bullet_point("Mes reservations (reservations.html): Historique et gestion des reservations")
    pdf.bullet_point("Administration (admin.html): Gestion des salles et utilisateurs (admin seulement)")

    pdf.add_page()
    pdf.section_title('5.2 Fonctionnalites')

    pdf.subsection_title('Fonctionnalites utilisateur:')
    pdf.bullet_point("Consulter la liste des salles disponibles avec leurs equipements")
    pdf.bullet_point("Verifier la disponibilite d'une salle pour une date donnee")
    pdf.bullet_point("Effectuer une reservation avec selection de creneau horaire")
    pdf.bullet_point("Visualiser ses reservations passees et futures")
    pdf.bullet_point("Annuler une reservation existante")
    pdf.ln(5)

    pdf.subsection_title('Fonctionnalites administrateur:')
    pdf.bullet_point("Ajouter, modifier et supprimer des salles")
    pdf.bullet_point("Gerer les equipements des salles (projecteur, tableau blanc, etc.)")
    pdf.bullet_point("Visualiser toutes les reservations du systeme")
    pdf.bullet_point("Gerer les utilisateurs et leurs roles")

    pdf.subsection_title('Types de salles:')
    room_types = [
        ['Type', 'Capacite', 'Usage recommande'],
        ['SMALL', '4-6 personnes', 'Reunions d\'equipe'],
        ['MEDIUM', '6-12 personnes', 'Presentations'],
        ['LARGE', '12-25 personnes', 'Conferences'],
    ]
    pdf.add_table(room_types[0], room_types[1:], [50, 60, 80])

    # ==================== PAGE 15: CONCLUSION ====================
    pdf.add_page()
    pdf.chapter_title('6. Conclusion')

    pdf.section_title('6.1 Bilan du projet')
    pdf.body_text(
        "Ce projet nous a permis de mettre en pratique les concepts fondamentaux des systemes distribues "
        "en developpant une application complete de gestion de reservations de salles de reunion. "
        "Nous avons implemente avec succes :"
    )
    pdf.bullet_point("Des services Web REST (JAX-RS) et SOAP (JAX-WS) pour l'API backend")
    pdf.bullet_point("Un service RMI pour les appels de methodes distantes")
    pdf.bullet_point("Un systeme de notifications en temps reel via TCP Socket")
    pdf.bullet_point("Une interface web moderne et responsive")
    pdf.bullet_point("Une gestion efficace des conflits de reservation")
    pdf.ln(5)

    pdf.section_title('6.2 Ameliorations futures')
    pdf.body_text("Plusieurs ameliorations pourraient etre envisagees pour ce projet :")
    pdf.bullet_point("Integration d'un systeme de calendrier synchronise (Google Calendar, Outlook)")
    pdf.bullet_point("Ajout de notifications par email pour les rappels de reservation")
    pdf.bullet_point("Implementation d'une application mobile (Android/iOS)")
    pdf.bullet_point("Ajout de statistiques avancees d'utilisation des salles")
    pdf.bullet_point("Support multi-sites pour les entreprises avec plusieurs localisations")
    pdf.ln(5)

    pdf.section_title('6.3 Competences acquises')
    pdf.body_text("A travers ce projet, nous avons developpe des competences en :")
    pdf.bullet_point("Conception et implementation d'architectures distribuees")
    pdf.bullet_point("Developpement de services Web (REST et SOAP)")
    pdf.bullet_point("Utilisation de Java RMI pour les appels distants")
    pdf.bullet_point("Programmation de serveurs TCP pour la communication en temps reel")
    pdf.bullet_point("Integration de bases de donnees MySQL avec JDBC")
    pdf.bullet_point("Developpement d'interfaces web modernes")
    pdf.ln(10)

    # Final note
    pdf.set_font('Helvetica', 'I', 10)
    pdf.set_text_color(100, 100, 100)
    pdf.set_x(10)
    pdf.multi_cell(190, 6,
        "Ce projet a ete realise dans le cadre du module Systemes Distribues a l'ISMAGI, "
        "Rabat, sous la supervision de notre professeur. Nous remercions l'equipe pedagogique "
        "pour leur accompagnement tout au long de ce projet."
    )

    # Save PDF
    pdf.output(OUTPUT_FILE)
    print(f"Report generated successfully: {OUTPUT_FILE}")


if __name__ == '__main__':
    generate_report()
