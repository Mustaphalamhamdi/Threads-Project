#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Generate Presentation Guide PDF - Complete Project Explanation
Meeting Room Reservation System - Distributed Systems Project
ISMAGI 2025-2026

This guide explains the project structure and how everything works.
"""

from fpdf import FPDF
from datetime import datetime
import os

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
IMAGES_DIR = os.path.join(SCRIPT_DIR, "images")
OUTPUT_FILE = os.path.join(SCRIPT_DIR, "Guide_Presentation_Projet.pdf")


class GuidePDF(FPDF):
    def __init__(self):
        super().__init__()
        self.set_auto_page_break(auto=True, margin=20)

    def header(self):
        if self.page_no() > 1:
            self.set_font('Helvetica', 'I', 9)
            self.set_text_color(100, 100, 100)
            self.set_x(10)
            self.cell(100, 8, 'Guide de Presentation - Systeme de Reservation')
            self.cell(90, 8, f'Page {self.page_no()}', align='R')
            self.ln(8)

    def footer(self):
        self.set_y(-12)
        self.set_font('Helvetica', 'I', 8)
        self.set_text_color(100, 100, 100)
        self.cell(0, 8, 'ISMAGI - CI2 G3 - Mustapha Lamhamdi Alaoui & Oussama Agourari', align='C')

    def title_page(self, title, subtitle=""):
        self.set_font('Helvetica', 'B', 24)
        self.set_text_color(0, 102, 204)
        self.set_y(80)
        self.multi_cell(0, 12, title, align='C')
        if subtitle:
            self.ln(10)
            self.set_font('Helvetica', '', 14)
            self.set_text_color(80, 80, 80)
            self.multi_cell(0, 8, subtitle, align='C')

    def chapter(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 16)
        self.set_text_color(0, 102, 204)
        self.cell(190, 10, title)
        self.ln(12)

    def section(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 13)
        self.set_text_color(51, 51, 51)
        self.cell(190, 8, title)
        self.ln(10)

    def subsection(self, title):
        self.set_x(10)
        self.set_font('Helvetica', 'B', 11)
        self.set_text_color(80, 80, 80)
        self.cell(190, 7, title)
        self.ln(8)

    def text(self, content):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 6, content)
        self.ln(3)

    def bullet(self, content):
        self.set_font('Helvetica', '', 11)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 6, f"  * {content}")

    def code(self, content, title=None):
        if title:
            self.set_font('Helvetica', 'B', 10)
            self.set_text_color(0, 102, 204)
            self.set_x(10)
            self.cell(190, 6, title)
            self.ln(6)
        self.set_font('Courier', '', 8)
        self.set_fill_color(245, 245, 245)
        self.set_text_color(0, 0, 0)
        self.set_x(10)
        self.multi_cell(190, 4, content, fill=True)
        self.ln(4)

    def important_box(self, content, title="Important"):
        self.set_fill_color(255, 243, 205)
        self.set_draw_color(255, 193, 7)
        self.set_x(10)
        self.rect(10, self.get_y(), 190, 20, 'DF')
        self.set_font('Helvetica', 'B', 10)
        self.set_text_color(133, 100, 4)
        self.set_x(15)
        self.cell(180, 6, title)
        self.ln(6)
        self.set_font('Helvetica', '', 10)
        self.set_x(15)
        self.multi_cell(180, 5, content)
        self.ln(8)

    def add_image(self, image_name, width=160, caption=None):
        image_path = os.path.join(IMAGES_DIR, image_name)
        if os.path.exists(image_path):
            x = (210 - width) / 2
            self.set_x(x)
            self.image(image_path, w=width)
            self.ln(3)
            if caption:
                self.set_font('Helvetica', 'I', 9)
                self.set_text_color(100, 100, 100)
                self.set_x(10)
                self.cell(190, 5, caption, align='C')
                self.ln(6)

    def file_tree(self, items):
        self.set_font('Courier', '', 9)
        self.set_text_color(0, 0, 0)
        for item in items:
            self.set_x(10)
            self.cell(190, 5, item)
            self.ln()
        self.ln(3)


def generate_guide():
    pdf = GuidePDF()
    pdf.set_title('Guide de Presentation - Systeme de Reservation de Salles')
    pdf.set_author('Mustapha Lamhamdi Alaoui, Oussama Agourari')

    # ==================== COVER PAGE ====================
    pdf.add_page()
    pdf.title_page(
        "Guide de Presentation",
        "Systeme Distribue de Gestion de Reservation\nde Salles de Reunion\n\n"
        "ISMAGI - CI2 G3\n"
        "Mustapha Lamhamdi Alaoui & Oussama Agourari\n\n"
        f"Date: {datetime.now().strftime('%d/%m/%Y')}"
    )

    # ==================== TABLE OF CONTENTS ====================
    pdf.add_page()
    pdf.chapter("Table des Matieres")

    toc = [
        ("1. Vue d'ensemble du projet", 3),
        ("2. Structure du projet", 4),
        ("3. Comment demarrer le projet", 6),
        ("4. Module COMMON - Code partage", 7),
        ("5. Module SERVER - Services Backend", 9),
        ("6. Module CLIENT - Application Desktop", 14),
        ("7. Module WEB - Interface Web", 15),
        ("8. Base de donnees MySQL", 17),
        ("9. Flux de communication", 18),
        ("10. Points cles pour la presentation", 20),
    ]

    pdf.set_font('Helvetica', '', 11)
    for item, page in toc:
        pdf.set_x(20)
        pdf.cell(150, 7, item)
        pdf.cell(20, 7, str(page), align='R')
        pdf.ln()

    # ==================== 1. VUE D'ENSEMBLE ====================
    pdf.add_page()
    pdf.chapter("1. Vue d'ensemble du projet")

    pdf.section("1.1 Qu'est-ce que ce projet?")
    pdf.text(
        "Ce projet est un systeme de reservation de salles de reunion qui utilise "
        "plusieurs technologies de systemes distribues pour permettre aux utilisateurs "
        "de reserver des salles via differentes interfaces (web et desktop)."
    )

    pdf.section("1.2 Technologies utilisees")
    pdf.bullet("JAX-RS (REST API) - Port 8081 : API legere pour les operations CRUD")
    pdf.bullet("JAX-WS (SOAP) - Port 8080 : Services web pour authentification")
    pdf.bullet("RMI (Remote Method Invocation) - Port 1099 : Appels de methodes distantes")
    pdf.bullet("TCP Socket - Port 9000 : Notifications en temps reel")
    pdf.bullet("MySQL - Port 3306 : Base de donnees relationnelle")
    pdf.bullet("HTML/CSS/JavaScript : Interface web")
    pdf.bullet("Java Swing : Client desktop")
    pdf.ln(5)

    pdf.section("1.3 Architecture globale")
    pdf.add_image('architecture_client_server.png', width=170, caption='Architecture Client-Serveur du systeme')

    # ==================== 2. STRUCTURE DU PROJET ====================
    pdf.add_page()
    pdf.chapter("2. Structure du projet")

    pdf.section("2.1 Organisation des dossiers")
    pdf.text("Le projet est organise en modules Maven avec la structure suivante:")
    pdf.ln(3)

    pdf.file_tree([
        "meeting-room-reservation/",
        "|-- pom.xml                    # POM parent Maven",
        "|-- common/                    # Module partage (DTOs, Models, RMI)",
        "|   |-- src/main/java/com/reservation/common/",
        "|       |-- dto/               # Data Transfer Objects",
        "|       |-- model/             # Entites (User, Room, Reservation)",
        "|       |-- rmi/               # Interface RMI",
        "|-- server/                    # Module serveur",
        "|   |-- src/main/java/com/reservation/server/",
        "|       |-- dao/               # Acces base de donnees",
        "|       |-- rest/              # Services REST (JAX-RS)",
        "|       |-- soap/              # Services SOAP (JAX-WS)",
        "|       |-- rmi/               # Implementation RMI",
        "|       |-- socket/            # Serveur notifications TCP",
        "|       |-- service/           # Logique metier",
        "|-- client/                    # Client desktop Java Swing",
        "|   |-- src/main/java/com/reservation/client/",
        "|       |-- ui/                # Interfaces graphiques",
        "|       |-- service/           # Connexion aux services",
        "|       |-- socket/            # Client notifications",
        "|-- web/                       # Interface web",
        "|   |-- index.html             # Page de connexion",
        "|   |-- dashboard.html         # Tableau de bord",
        "|   |-- js/                    # Scripts JavaScript",
        "|-- database/",
        "    |-- schema.sql             # Script creation BDD",
    ])

    pdf.add_page()
    pdf.section("2.2 Diagramme des modules")
    pdf.add_image('module_structure.png', width=150, caption='Structure des modules Maven')

    pdf.section("2.3 Role de chaque module")
    pdf.subsection("Module COMMON")
    pdf.text("Contient le code partage entre le serveur et les clients: modeles de donnees, "
             "DTOs, et l'interface RMI. Ce module est une dependance des autres modules.")

    pdf.subsection("Module SERVER")
    pdf.text("Le coeur du systeme. Il expose tous les services (REST, SOAP, RMI, Socket) "
             "et gere la logique metier et l'acces a la base de donnees.")

    pdf.subsection("Module CLIENT")
    pdf.text("Application desktop Java Swing qui utilise RMI pour communiquer avec le serveur "
             "et recoit les notifications via TCP Socket.")

    pdf.subsection("Module WEB")
    pdf.text("Interface web HTML/CSS/JavaScript qui communique avec le serveur via l'API REST.")

    # ==================== 3. COMMENT DEMARRER ====================
    pdf.add_page()
    pdf.chapter("3. Comment demarrer le projet")

    pdf.section("3.1 Prerequis")
    pdf.bullet("Java 17 ou superieur installe")
    pdf.bullet("Maven 3.6+ installe")
    pdf.bullet("MySQL 8.0+ en cours d'execution")
    pdf.bullet("La base de donnees 'room_reservation' creee avec schema.sql")
    pdf.ln(5)

    pdf.section("3.2 Etapes de demarrage")

    pdf.subsection("Etape 1: Creer la base de donnees")
    pdf.code("mysql -u root -p < database/schema.sql", "Terminal:")

    pdf.subsection("Etape 2: Compiler le projet")
    pdf.code("mvn clean package -DskipTests", "Terminal:")

    pdf.subsection("Etape 3: Demarrer le serveur")
    pdf.code("./run-server.sh\n# ou\njava --add-opens java.base/jdk.internal.misc=ALL-UNNAMED \\\n     -jar server/target/server-1.0.0.jar", "Terminal 1:")

    pdf.subsection("Etape 4: Demarrer l'interface web")
    pdf.code("./run-client.sh\n# ou\ncd web && python3 -m http.server 3000", "Terminal 2:")

    pdf.subsection("Etape 5: Acceder a l'application")
    pdf.text("Ouvrir http://localhost:3000 dans un navigateur")
    pdf.ln(3)

    pdf.important_box("Identifiants par defaut:\n- Admin: admin / admin123\n- User: user / user123", "Connexion")

    # ==================== 4. MODULE COMMON ====================
    pdf.add_page()
    pdf.chapter("4. Module COMMON - Code partage")

    pdf.section("4.1 Les modeles (Entites)")
    pdf.text("Les modeles representent les entites de la base de donnees:")

    pdf.subsection("User.java - Utilisateur")
    pdf.code('''public class User implements Serializable {
    private int id;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private UserRole role;  // ADMIN ou USER
    // getters/setters...
}''')

    pdf.subsection("Room.java - Salle de reunion")
    pdf.code('''public class Room implements Serializable {
    private int id;
    private String name;
    private RoomType roomType;  // SMALL, MEDIUM, LARGE
    private int capacity;
    private boolean hasWhiteboard;
    private boolean hasProjector;
    private boolean hasVideoConference;
    // getters/setters...
}''')

    pdf.add_page()
    pdf.subsection("Reservation.java - Reservation")
    pdf.code('''public class Reservation implements Serializable {
    private int id;
    private int userId;
    private int roomId;
    private String title;
    private LocalDate reservationDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private ReservationStatus status;  // CONFIRMED, CANCELLED, PENDING
    // getters/setters...
}''')

    pdf.section("4.2 Interface RMI")
    pdf.text("L'interface RMI definit les methodes que le client peut appeler a distance:")
    pdf.code('''public interface ReservationRMI extends Remote {
    // Gestion des salles
    List<Room> getAllRooms() throws RemoteException;
    Room getRoomById(int id) throws RemoteException;

    // Gestion des reservations
    List<Reservation> getReservationsByUser(int userId) throws RemoteException;
    Reservation createReservation(Reservation reservation) throws RemoteException;
    boolean cancelReservation(int reservationId, int userId) throws RemoteException;

    // Verification disponibilite
    boolean checkAvailability(int roomId, LocalDate date,
                             LocalTime start, LocalTime end) throws RemoteException;
}''')

    # ==================== 5. MODULE SERVER ====================
    pdf.add_page()
    pdf.chapter("5. Module SERVER - Services Backend")

    pdf.section("5.1 Point d'entree: ServerMain.java")
    pdf.text("Le fichier ServerMain.java demarre tous les services du serveur:")
    pdf.code('''public class ServerMain {
    public static void main(String[] args) {
        // 1. Test connexion base de donnees
        testDatabaseConnection();

        // 2. Demarrer serveur notifications TCP (port 9000)
        startNotificationServer();

        // 3. Demarrer services SOAP (port 8080)
        startSOAPServices();

        // 4. Demarrer services REST (port 8081)
        startRESTServices();

        // 5. Demarrer service RMI (port 1099)
        startRMIService();
    }
}''')

    pdf.section("5.2 Services REST (JAX-RS)")
    pdf.text("Les services REST sont implementes avec Jersey et exposes sur le port 8081.")
    pdf.add_image('services_communication.png', width=160, caption='Communication entre services')

    pdf.add_page()
    pdf.subsection("RoomResource.java - API des salles")
    pdf.code('''@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
public class RoomResource {
    private final RoomDAO roomDAO = new RoomDAO();

    @GET  // GET /api/rooms
    public Response getAllRooms() {
        List<Room> rooms = roomDAO.findAll();
        return Response.ok(ApiResponse.success(rooms)).build();
    }

    @GET
    @Path("/{id}")  // GET /api/rooms/123
    public Response getRoomById(@PathParam("id") int id) {
        Room room = roomDAO.findById(id);
        return Response.ok(ApiResponse.success(room)).build();
    }

    @POST  // POST /api/rooms
    public Response createRoom(Room room, @QueryParam("adminUserId") int adminId) {
        Room created = roomDAO.create(room);
        return Response.status(Status.CREATED)
                       .entity(ApiResponse.success(created)).build();
    }
}''')

    pdf.add_page()
    pdf.subsection("ReservationResource.java - API des reservations")
    pdf.code('''@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
public class ReservationResource {
    private final ReservationService service = new ReservationService();

    @POST  // Creer une reservation
    public Response createReservation(ReservationRequest request) {
        // Verifier disponibilite
        if (!service.checkAvailability(request.getRoomId(),
                request.getDate(), request.getStartTime(), request.getEndTime())) {
            return Response.status(Status.CONFLICT)
                .entity(ApiResponse.error("Salle deja reservee")).build();
        }

        // Creer la reservation
        Reservation reservation = service.createReservation(request);

        // Envoyer notification aux autres clients
        notificationServer.broadcast("Nouvelle reservation: " + reservation.getTitle());

        return Response.status(Status.CREATED)
                       .entity(ApiResponse.success(reservation)).build();
    }
}''')

    pdf.section("5.3 Services SOAP (JAX-WS)")
    pdf.text("Les services SOAP sont utilises pour l'authentification des utilisateurs:")

    pdf.code('''@WebService(serviceName = "UserService")
public class UserSOAPService {
    private final UserDAO userDAO = new UserDAO();

    @WebMethod
    public AuthResponse authenticateUser(String username, String password) {
        User user = userDAO.authenticate(username, password);
        if (user != null) {
            return new AuthResponse(true, "Authentification reussie", user);
        }
        return new AuthResponse(false, "Identifiants invalides", null);
    }

    @WebMethod
    public User registerUser(String username, String password,
                            String email, String fullName) {
        User user = new User(username, password, email, fullName);
        return userDAO.create(user);
    }
}''')

    pdf.add_page()
    pdf.section("5.4 Service RMI")
    pdf.text("Le service RMI permet aux clients Java d'appeler des methodes a distance:")

    pdf.code('''public class ReservationRMIImpl extends UnicastRemoteObject
                                        implements ReservationRMI {
    private final RoomDAO roomDAO = new RoomDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    @Override
    public List<Room> getAllRooms() throws RemoteException {
        return roomDAO.findAll();
    }

    @Override
    public Reservation createReservation(Reservation reservation)
            throws RemoteException {
        // Verifier disponibilite
        if (hasConflict(reservation)) {
            throw new RemoteException("Conflit de reservation");
        }
        return reservationDAO.create(reservation);
    }
}

// Enregistrement du service RMI
Registry registry = LocateRegistry.createRegistry(1099);
ReservationRMI service = new ReservationRMIImpl();
registry.rebind("ReservationService", service);''')

    pdf.section("5.5 Serveur de notifications TCP")
    pdf.text("Le serveur TCP envoie des notifications en temps reel aux clients connectes:")

    pdf.code('''public class NotificationServer extends Thread {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();

    public void run() {
        serverSocket = new ServerSocket(9000);
        while (running) {
            Socket clientSocket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(clientSocket);
            clients.add(handler);
            handler.start();
        }
    }

    public void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }
}''')

    # ==================== 6. MODULE CLIENT ====================
    pdf.add_page()
    pdf.chapter("6. Module CLIENT - Application Desktop")

    pdf.section("6.1 Architecture du client")
    pdf.text("Le client desktop Java Swing se connecte au serveur via RMI et recoit "
             "les notifications via TCP Socket.")

    pdf.subsection("ServiceConnector.java - Connexion au serveur")
    pdf.code('''public class ServiceConnector {
    private ReservationRMI rmiService;

    public void connect() throws Exception {
        // Connexion RMI
        Registry registry = LocateRegistry.getRegistry("localhost", 1099);
        rmiService = (ReservationRMI) registry.lookup("ReservationService");

        // Connexion Socket pour notifications
        NotificationClient notifClient = new NotificationClient("localhost", 9000);
        notifClient.connect();
    }

    public List<Room> getRooms() throws RemoteException {
        return rmiService.getAllRooms();
    }
}''')

    pdf.section("6.2 Interfaces graphiques (Swing)")
    pdf.text("Le client utilise plusieurs panels Swing:")
    pdf.bullet("LoginPanel: Ecran de connexion")
    pdf.bullet("MainDashboard: Tableau de bord principal")
    pdf.bullet("RoomListPanel: Liste des salles disponibles")
    pdf.bullet("ReservationPanel: Formulaire de reservation")
    pdf.bullet("MyReservationsPanel: Historique des reservations")
    pdf.bullet("AdminPanel: Gestion des salles (admin)")

    # ==================== 7. MODULE WEB ====================
    pdf.add_page()
    pdf.chapter("7. Module WEB - Interface Web")

    pdf.section("7.1 Structure des fichiers")
    pdf.file_tree([
        "web/",
        "|-- index.html          # Page de connexion",
        "|-- dashboard.html      # Tableau de bord",
        "|-- js/",
        "    |-- config.js       # Configuration (URLs des APIs)",
        "    |-- api.js          # Fonctions d'appel API REST",
        "    |-- auth.js         # Gestion authentification",
        "    |-- dashboard.js    # Logique du tableau de bord",
    ])

    pdf.section("7.2 Configuration (config.js)")
    pdf.code('''const API_CONFIG = {
    REST_BASE_URL: 'http://localhost:8081/api',
    SOAP_BASE_URL: 'http://localhost:8080/soap'
};''')

    pdf.section("7.3 Appels API REST (api.js)")
    pdf.code('''const api = {
    async get(endpoint) {
        const response = await fetch(API_CONFIG.REST_BASE_URL + endpoint);
        if (!response.ok) throw new Error('Erreur HTTP ' + response.status);
        return await response.json();
    },

    async post(endpoint, data) {
        const response = await fetch(API_CONFIG.REST_BASE_URL + endpoint, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(data)
        });
        return await response.json();
    }
};

// Exemple d'utilisation
async function loadRooms() {
    const result = await api.get('/rooms');
    if (result.success) {
        displayRooms(result.data);
    }
}''')

    pdf.add_page()
    pdf.section("7.4 Authentification (auth.js)")
    pdf.code('''async function handleLogin(username, password) {
    // Appel API REST pour authentification
    const response = await fetch(API_CONFIG.REST_BASE_URL + '/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
    });

    const data = await response.json();

    if (data.success) {
        // Stocker l'utilisateur en session
        sessionStorage.setItem('currentUser', JSON.stringify(data.data));
        window.location.href = 'dashboard.html';
    } else {
        showError('Identifiants invalides');
    }
}''')

    pdf.section("7.5 Apercu de l'interface")
    pdf.add_image('ui_mockup.png', width=160, caption='Apercu de l\'interface web')

    # ==================== 8. BASE DE DONNEES ====================
    pdf.add_page()
    pdf.chapter("8. Base de donnees MySQL")

    pdf.section("8.1 Schema de la base de donnees")
    pdf.add_image('er_diagram.png', width=160, caption='Diagramme Entite-Relation')

    pdf.section("8.2 Tables principales")
    pdf.code('''-- Table des utilisateurs
CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100),
    full_name VARCHAR(100),
    role ENUM('ADMIN', 'USER') DEFAULT 'USER'
);

-- Table des salles
CREATE TABLE rooms (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    room_type ENUM('SMALL', 'MEDIUM', 'LARGE'),
    capacity INT,
    has_whiteboard BOOLEAN DEFAULT FALSE,
    has_projector BOOLEAN DEFAULT FALSE,
    has_video_conference BOOLEAN DEFAULT FALSE
);

-- Table des reservations
CREATE TABLE reservations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT REFERENCES users(id),
    room_id INT REFERENCES rooms(id),
    title VARCHAR(200),
    reservation_date DATE,
    start_time TIME,
    end_time TIME,
    status ENUM('CONFIRMED', 'CANCELLED', 'PENDING')
);''')

    # ==================== 9. FLUX DE COMMUNICATION ====================
    pdf.add_page()
    pdf.chapter("9. Flux de communication")

    pdf.section("9.1 Scenario: Creer une reservation")
    pdf.add_image('reservation_sequence.png', width=150, caption='Sequence de reservation')

    pdf.text("Etapes detaillees:")
    pdf.bullet("1. L'utilisateur remplit le formulaire de reservation dans l'interface web")
    pdf.bullet("2. JavaScript envoie une requete POST /api/reservations au serveur REST")
    pdf.bullet("3. Le serveur verifie la disponibilite de la salle dans la base de donnees")
    pdf.bullet("4. Si disponible, la reservation est creee et stockee en base")
    pdf.bullet("5. Le serveur envoie une notification TCP a tous les clients connectes")
    pdf.bullet("6. Le serveur retourne la reservation creee au client web")

    pdf.add_page()
    pdf.section("9.2 Detection des conflits")
    pdf.add_image('conflict_detection_flow.png', width=130, caption='Algorithme de detection des conflits')

    pdf.text("L'algorithme verifie qu'il n'y a pas de chevauchement de creneaux horaires "
             "pour la meme salle a la meme date.")

    # ==================== 10. POINTS CLES ====================
    pdf.add_page()
    pdf.chapter("10. Points cles pour la presentation")

    pdf.section("10.1 Les 4 technologies de communication")

    pdf.subsection("1. REST (JAX-RS) - Port 8081")
    pdf.bullet("API legere basee sur HTTP")
    pdf.bullet("Format JSON pour les echanges")
    pdf.bullet("Utilise par l'interface web")
    pdf.bullet("Endpoints: GET/POST/PUT/DELETE")
    pdf.ln(3)

    pdf.subsection("2. SOAP (JAX-WS) - Port 8080")
    pdf.bullet("Protocole base sur XML")
    pdf.bullet("Plus structure que REST")
    pdf.bullet("Utilise pour l'authentification")
    pdf.bullet("Genere automatiquement le WSDL")
    pdf.ln(3)

    pdf.subsection("3. RMI - Port 1099")
    pdf.bullet("Appels de methodes a distance en Java")
    pdf.bullet("Serialisation automatique des objets")
    pdf.bullet("Utilise par le client desktop")
    pdf.bullet("Interface definie dans le module common")
    pdf.ln(3)

    pdf.subsection("4. TCP Socket - Port 9000")
    pdf.bullet("Communication bidirectionnelle en temps reel")
    pdf.bullet("Notifications push aux clients")
    pdf.bullet("Synchronisation entre utilisateurs")
    pdf.ln(5)

    pdf.section("10.2 Resume des ports")
    pdf.code('''Ports utilises:
- 8080  : Services SOAP (JAX-WS)
- 8081  : API REST (JAX-RS)
- 1099  : Registry RMI
- 9000  : Serveur notifications TCP
- 3306  : MySQL
- 3000  : Serveur web (Python http.server)''')

    pdf.add_page()
    pdf.section("10.3 Commandes utiles pour la demo")

    pdf.subsection("Tester l'API REST:")
    pdf.code('''# Lister les salles
curl http://localhost:8081/api/rooms

# Authentification
curl -X POST http://localhost:8081/api/auth/login \\
     -H "Content-Type: application/json" \\
     -d '{"username":"admin","password":"admin123"}'

# Creer une reservation
curl -X POST http://localhost:8081/api/reservations \\
     -H "Content-Type: application/json" \\
     -d '{"userId":1,"roomId":2,"title":"Reunion","reservationDate":"2026-01-25","startTime":"10:00","endTime":"11:00"}'
''')

    pdf.subsection("URLs pour la presentation:")
    pdf.code('''Interface web:     http://localhost:3000
API REST:          http://localhost:8081/api
SOAP WSDL User:    http://localhost:8080/soap/user?wsdl
SOAP WSDL Reserv:  http://localhost:8080/soap/reservation?wsdl''')

    pdf.section("10.4 Questions frequentes")

    pdf.subsection("Q: Pourquoi utiliser plusieurs technologies?")
    pdf.text("R: Chaque technologie a ses avantages. REST est simple et leger pour le web, "
             "SOAP est plus structure pour les operations critiques, RMI est efficace pour "
             "les clients Java, et les sockets permettent les notifications en temps reel.")

    pdf.subsection("Q: Comment sont geres les conflits?")
    pdf.text("R: Avant chaque reservation, le systeme verifie dans la base de donnees "
             "qu'il n'existe pas de reservation pour la meme salle avec un chevauchement "
             "de creneaux horaires.")

    pdf.subsection("Q: Comment fonctionne la notification en temps reel?")
    pdf.text("R: Quand une reservation est creee, le serveur envoie un message a tous "
             "les clients connectes via TCP Socket. Les clients mettent alors a jour "
             "leur affichage automatiquement.")

    # Save
    pdf.output(OUTPUT_FILE)
    print(f"Guide generated successfully: {OUTPUT_FILE}")


if __name__ == '__main__':
    generate_guide()
