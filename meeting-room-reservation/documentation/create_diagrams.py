#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Create diagrams and illustrations for the Meeting Room Reservation System Report
"""

import matplotlib.pyplot as plt
import matplotlib.patches as mpatches
from matplotlib.patches import FancyBboxPatch, FancyArrowPatch, Circle, Rectangle
import numpy as np
import os

# Output directory
OUTPUT_DIR = os.path.dirname(os.path.abspath(__file__)) + "/images"
os.makedirs(OUTPUT_DIR, exist_ok=True)

# Color scheme
COLORS = {
    'primary': '#0066CC',
    'secondary': '#4CAF50',
    'accent': '#FF9800',
    'light_blue': '#E3F2FD',
    'light_green': '#E8F5E9',
    'light_orange': '#FFF3E0',
    'gray': '#757575',
    'dark': '#333333',
    'white': '#FFFFFF',
    'red': '#F44336',
    'purple': '#9C27B0'
}


def create_client_server_architecture():
    """Create 3-tier client-server architecture diagram"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 8))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Title
    ax.text(6, 7.5, 'Architecture Client-Serveur Distribuee', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Client Layer (left)
    client_box = FancyBboxPatch((0.5, 2), 2.5, 4, boxstyle="round,pad=0.1",
                                 facecolor=COLORS['light_blue'], edgecolor=COLORS['primary'], linewidth=2)
    ax.add_patch(client_box)
    ax.text(1.75, 5.5, 'CLIENTS', fontsize=12, fontweight='bold', ha='center', color=COLORS['primary'])

    # Client components
    for i, (name, y) in enumerate([('Interface Web', 4.5), ('Desktop Java', 3.5), ('API Consumer', 2.5)]):
        rect = FancyBboxPatch((0.7, y-0.3), 2.1, 0.6, boxstyle="round,pad=0.05",
                              facecolor=COLORS['white'], edgecolor=COLORS['primary'], linewidth=1)
        ax.add_patch(rect)
        ax.text(1.75, y, name, fontsize=9, ha='center', va='center')

    # Server Layer (middle)
    server_box = FancyBboxPatch((4, 1), 4, 6, boxstyle="round,pad=0.1",
                                 facecolor=COLORS['light_green'], edgecolor=COLORS['secondary'], linewidth=2)
    ax.add_patch(server_box)
    ax.text(6, 6.5, 'SERVEUR', fontsize=12, fontweight='bold', ha='center', color=COLORS['secondary'])

    # Server components
    services = [
        ('REST API (JAX-RS)', 5.5, COLORS['primary']),
        ('SOAP Services (JAX-WS)', 4.5, COLORS['accent']),
        ('RMI Service', 3.5, COLORS['purple']),
        ('Socket TCP', 2.5, COLORS['red']),
        ('Business Logic', 1.5, COLORS['gray'])
    ]
    for name, y, color in services:
        rect = FancyBboxPatch((4.3, y-0.3), 3.4, 0.6, boxstyle="round,pad=0.05",
                              facecolor=COLORS['white'], edgecolor=color, linewidth=1.5)
        ax.add_patch(rect)
        ax.text(6, y, name, fontsize=9, ha='center', va='center')

    # Database Layer (right)
    db_box = FancyBboxPatch((9, 2.5), 2.5, 3, boxstyle="round,pad=0.1",
                            facecolor=COLORS['light_orange'], edgecolor=COLORS['accent'], linewidth=2)
    ax.add_patch(db_box)
    ax.text(10.25, 5, 'BASE DE DONNEES', fontsize=11, fontweight='bold', ha='center', color=COLORS['accent'])

    # Database icon
    ax.text(10.25, 4, 'MySQL', fontsize=14, ha='center', va='center', fontweight='bold')
    ax.text(10.25, 3.3, 'users\nrooms\nreservations', fontsize=8, ha='center', va='center')

    # Arrows
    # Client to Server
    ax.annotate('', xy=(4, 4), xytext=(3, 4),
                arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=2))
    ax.text(3.5, 4.3, 'HTTP/RMI', fontsize=8, ha='center', color=COLORS['gray'])

    # Server to Database
    ax.annotate('', xy=(9, 4), xytext=(8, 4),
                arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=2))
    ax.text(8.5, 4.3, 'JDBC', fontsize=8, ha='center', color=COLORS['gray'])

    # Port labels
    ax.text(4.1, 0.5, 'Ports: REST:8081 | SOAP:8080 | RMI:1099 | Socket:9000',
            fontsize=9, ha='left', color=COLORS['gray'], style='italic')

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/architecture_client_server.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: architecture_client_server.png")


def create_module_structure():
    """Create Maven module structure diagram"""
    fig, ax = plt.subplots(1, 1, figsize=(10, 8))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Title
    ax.text(5, 7.5, 'Structure des Modules Maven', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Parent POM
    parent = FancyBboxPatch((3, 6), 4, 1, boxstyle="round,pad=0.1",
                            facecolor=COLORS['light_blue'], edgecolor=COLORS['primary'], linewidth=2)
    ax.add_patch(parent)
    ax.text(5, 6.5, 'meeting-room-reservation\n(Parent POM)', fontsize=10, ha='center', va='center', fontweight='bold')

    # Modules
    modules = [
        ('common', 0.5, COLORS['secondary'], 'DTOs\nModels\nInterfaces RMI'),
        ('server', 3.5, COLORS['accent'], 'REST/SOAP Services\nDAO Layer\nBusiness Logic'),
        ('client', 6.5, COLORS['purple'], 'Desktop Client\nRMI Consumer\nSocket Client'),
    ]

    for name, x, color, desc in modules:
        # Module box
        box = FancyBboxPatch((x, 2), 3, 3, boxstyle="round,pad=0.1",
                             facecolor='white', edgecolor=color, linewidth=2)
        ax.add_patch(box)
        ax.text(x+1.5, 4.5, name, fontsize=12, ha='center', va='center', fontweight='bold', color=color)
        ax.text(x+1.5, 3.2, desc, fontsize=8, ha='center', va='center')

        # Arrow from parent
        ax.annotate('', xy=(x+1.5, 5), xytext=(5, 6),
                    arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5,
                                   connectionstyle="arc3,rad=0.1"))

    # Dependencies
    ax.annotate('', xy=(3.5, 3.5), xytext=(2, 3.5),
                arrowprops=dict(arrowstyle='->', color=COLORS['red'], lw=1.5, linestyle='--'))
    ax.text(2.75, 3.8, 'depends', fontsize=7, ha='center', color=COLORS['red'])

    ax.annotate('', xy=(6.5, 3.5), xytext=(5, 3.5),
                arrowprops=dict(arrowstyle='->', color=COLORS['red'], lw=1.5, linestyle='--'))
    ax.text(5.75, 3.8, 'depends', fontsize=7, ha='center', color=COLORS['red'])

    # Legend
    ax.text(5, 0.8, 'Fleches pleines: heritage | Fleches pointillees: dependances',
            fontsize=9, ha='center', color=COLORS['gray'], style='italic')

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/module_structure.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: module_structure.png")


def create_services_communication():
    """Create services communication flow diagram"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 8))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Title
    ax.text(6, 7.5, 'Communication entre Services', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Client
    client = FancyBboxPatch((0.5, 3), 2, 2, boxstyle="round,pad=0.1",
                            facecolor=COLORS['light_blue'], edgecolor=COLORS['primary'], linewidth=2)
    ax.add_patch(client)
    ax.text(1.5, 4, 'Client\nWeb/Desktop', fontsize=10, ha='center', va='center', fontweight='bold')

    # Services
    services = [
        ('REST\n(JAX-RS)', 4, 6, COLORS['primary'], ':8081'),
        ('SOAP\n(JAX-WS)', 4, 4, COLORS['accent'], ':8080'),
        ('RMI', 4, 2, COLORS['purple'], ':1099'),
    ]

    for name, x, y, color, port in services:
        box = FancyBboxPatch((x, y-0.75), 2, 1.5, boxstyle="round,pad=0.1",
                             facecolor='white', edgecolor=color, linewidth=2)
        ax.add_patch(box)
        ax.text(x+1, y, name, fontsize=10, ha='center', va='center', fontweight='bold')
        ax.text(x+1, y-0.5, port, fontsize=8, ha='center', va='center', color=COLORS['gray'])

        # Arrow from client
        ax.annotate('', xy=(x, y), xytext=(2.5, 4),
                    arrowprops=dict(arrowstyle='<->', color=color, lw=1.5))

    # Server Core
    server = FancyBboxPatch((7, 2.5), 2, 3, boxstyle="round,pad=0.1",
                            facecolor=COLORS['light_green'], edgecolor=COLORS['secondary'], linewidth=2)
    ax.add_patch(server)
    ax.text(8, 4.7, 'Server Core', fontsize=11, ha='center', va='center', fontweight='bold')
    ax.text(8, 3.7, 'Business\nLogic', fontsize=9, ha='center', va='center')
    ax.text(8, 2.9, 'DAO Layer', fontsize=9, ha='center', va='center')

    # Arrows to server
    for y in [6, 4, 2]:
        ax.annotate('', xy=(7, 4), xytext=(6, y),
                    arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))

    # Database
    db = FancyBboxPatch((10, 3), 1.5, 2, boxstyle="round,pad=0.1",
                        facecolor=COLORS['light_orange'], edgecolor=COLORS['accent'], linewidth=2)
    ax.add_patch(db)
    ax.text(10.75, 4, 'MySQL', fontsize=10, ha='center', va='center', fontweight='bold')
    ax.text(10.75, 3.4, ':3306', fontsize=8, ha='center', va='center', color=COLORS['gray'])

    ax.annotate('', xy=(10, 4), xytext=(9, 4),
                arrowprops=dict(arrowstyle='<->', color=COLORS['gray'], lw=1.5))

    # Socket notification (bottom)
    socket = FancyBboxPatch((4, 0.3), 2, 1, boxstyle="round,pad=0.1",
                            facecolor='white', edgecolor=COLORS['red'], linewidth=2)
    ax.add_patch(socket)
    ax.text(5, 0.8, 'Socket TCP :9000', fontsize=9, ha='center', va='center', fontweight='bold')

    ax.annotate('', xy=(2.5, 3), xytext=(4, 0.8),
                arrowprops=dict(arrowstyle='<-', color=COLORS['red'], lw=1.5, linestyle='--'))
    ax.text(2.8, 1.8, 'Notifications\nTemps Reel', fontsize=8, ha='center', color=COLORS['red'])

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/services_communication.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: services_communication.png")


def create_er_diagram():
    """Create Entity-Relationship diagram"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 8))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Title
    ax.text(6, 7.5, 'Diagramme Entite-Relation', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Users table
    users_box = FancyBboxPatch((0.5, 3), 3, 3.5, boxstyle="round,pad=0.05",
                               facecolor=COLORS['light_blue'], edgecolor=COLORS['primary'], linewidth=2)
    ax.add_patch(users_box)
    ax.text(2, 6.1, 'USERS', fontsize=12, ha='center', va='center', fontweight='bold', color=COLORS['primary'])
    users_fields = ['PK id INT', 'username VARCHAR(50)', 'password VARCHAR(255)',
                    'email VARCHAR(100)', 'full_name VARCHAR(100)', 'role ENUM']
    for i, field in enumerate(users_fields):
        ax.text(0.7, 5.5-i*0.4, field, fontsize=8, ha='left', va='center',
                fontfamily='monospace')

    # Rooms table
    rooms_box = FancyBboxPatch((8.5, 3), 3, 3.5, boxstyle="round,pad=0.05",
                               facecolor=COLORS['light_green'], edgecolor=COLORS['secondary'], linewidth=2)
    ax.add_patch(rooms_box)
    ax.text(10, 6.1, 'ROOMS', fontsize=12, ha='center', va='center', fontweight='bold', color=COLORS['secondary'])
    rooms_fields = ['PK id INT', 'name VARCHAR(100)', 'room_type ENUM',
                    'capacity INT', 'has_whiteboard BOOL', 'has_projector BOOL']
    for i, field in enumerate(rooms_fields):
        ax.text(8.7, 5.5-i*0.4, field, fontsize=8, ha='left', va='center',
                fontfamily='monospace')

    # Reservations table (center)
    res_box = FancyBboxPatch((4, 0.5), 4, 4, boxstyle="round,pad=0.05",
                             facecolor=COLORS['light_orange'], edgecolor=COLORS['accent'], linewidth=2)
    ax.add_patch(res_box)
    ax.text(6, 4.1, 'RESERVATIONS', fontsize=12, ha='center', va='center', fontweight='bold', color=COLORS['accent'])
    res_fields = ['PK id INT', 'FK user_id INT', 'FK room_id INT', 'title VARCHAR(200)',
                  'reservation_date DATE', 'start_time TIME', 'end_time TIME', 'status ENUM']
    for i, field in enumerate(res_fields):
        ax.text(4.2, 3.5-i*0.35, field, fontsize=8, ha='left', va='center',
                fontfamily='monospace')

    # Relationships
    # Users -> Reservations (1:N)
    ax.annotate('', xy=(4, 2.5), xytext=(3.5, 4.5),
                arrowprops=dict(arrowstyle='-', color=COLORS['gray'], lw=2))
    ax.plot([3.5, 3.7], [4.5, 4.3], 'k-', lw=2)
    ax.plot([3.5, 3.7], [4.5, 4.7], 'k-', lw=2)
    ax.text(3.3, 3.5, '1:N', fontsize=10, ha='center', fontweight='bold', color=COLORS['gray'])

    # Rooms -> Reservations (1:N)
    ax.annotate('', xy=(8, 2.5), xytext=(8.5, 4.5),
                arrowprops=dict(arrowstyle='-', color=COLORS['gray'], lw=2))
    ax.plot([8.5, 8.3], [4.5, 4.3], 'k-', lw=2)
    ax.plot([8.5, 8.3], [4.5, 4.7], 'k-', lw=2)
    ax.text(8.7, 3.5, '1:N', fontsize=10, ha='center', fontweight='bold', color=COLORS['gray'])

    # Legend
    ax.text(6, 0.1, 'PK = Primary Key | FK = Foreign Key | Relations: Un utilisateur peut avoir plusieurs reservations',
            fontsize=8, ha='center', color=COLORS['gray'], style='italic')

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/er_diagram.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: er_diagram.png")


def create_conflict_detection_flow():
    """Create conflict detection algorithm flowchart"""
    fig, ax = plt.subplots(1, 1, figsize=(10, 12))
    ax.set_xlim(0, 10)
    ax.set_ylim(0, 12)
    ax.axis('off')

    # Title
    ax.text(5, 11.5, 'Algorithme de Detection des Conflits', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Start
    start = Circle((5, 10.5), 0.4, facecolor=COLORS['secondary'], edgecolor=COLORS['dark'])
    ax.add_patch(start)
    ax.text(5, 10.5, 'Debut', fontsize=9, ha='center', va='center', color='white', fontweight='bold')

    # Process boxes
    boxes = [
        (5, 9.2, 'Recevoir demande\nde reservation', 'process'),
        (5, 7.5, 'Verifier disponibilite\nde la salle', 'process'),
        (5, 5.8, 'Conflit\ndetecte?', 'decision'),
        (2, 4, 'Chercher creneaux\nalternatifs', 'process'),
        (2, 2.3, 'Proposer\nalternatives', 'process'),
        (8, 5.8, 'Creer\nreservation', 'process'),
        (8, 4, 'Envoyer\nnotification', 'process'),
        (5, 0.8, 'Fin', 'end'),
    ]

    for x, y, text, btype in boxes:
        if btype == 'process':
            box = FancyBboxPatch((x-1.3, y-0.5), 2.6, 1, boxstyle="round,pad=0.1",
                                 facecolor=COLORS['light_blue'], edgecolor=COLORS['primary'], linewidth=1.5)
            ax.add_patch(box)
            ax.text(x, y, text, fontsize=9, ha='center', va='center')
        elif btype == 'decision':
            # Diamond shape
            diamond = plt.Polygon([(x, y+0.6), (x+1.2, y), (x, y-0.6), (x-1.2, y)],
                                  facecolor=COLORS['light_orange'], edgecolor=COLORS['accent'], linewidth=1.5)
            ax.add_patch(diamond)
            ax.text(x, y, text, fontsize=8, ha='center', va='center')
        elif btype == 'end':
            end = Circle((x, y), 0.4, facecolor=COLORS['red'], edgecolor=COLORS['dark'])
            ax.add_patch(end)
            ax.text(x, y, text, fontsize=9, ha='center', va='center', color='white', fontweight='bold')

    # Arrows
    arrows = [
        ((5, 10.1), (5, 9.7)),  # Start -> Process 1
        ((5, 8.7), (5, 8)),     # Process 1 -> Process 2
        ((5, 7), (5, 6.4)),     # Process 2 -> Decision
        ((3.8, 5.8), (3.3, 5.8), (2, 4.5)),  # Decision -> Left (Yes)
        ((6.2, 5.8), (7, 5.8), (8, 6.3)),    # Decision -> Right (No)
        ((2, 3.5), (2, 2.8)),   # Left process -> propose
        ((8, 5.3), (8, 4.5)),   # Create -> Notify
        ((2, 1.8), (2, 0.8), (4.6, 0.8)),    # Left end
        ((8, 3.5), (8, 0.8), (5.4, 0.8)),    # Right end
    ]

    # Simple arrows
    ax.annotate('', xy=(5, 9.7), xytext=(5, 10.1), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))
    ax.annotate('', xy=(5, 8), xytext=(5, 8.7), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))
    ax.annotate('', xy=(5, 6.4), xytext=(5, 7), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))

    # Decision arrows
    ax.annotate('', xy=(2, 4.5), xytext=(3.8, 5.8), arrowprops=dict(arrowstyle='->', color=COLORS['red'], lw=1.5))
    ax.text(2.5, 5.4, 'OUI', fontsize=9, fontweight='bold', color=COLORS['red'])

    ax.annotate('', xy=(8, 6.3), xytext=(6.2, 5.8), arrowprops=dict(arrowstyle='->', color=COLORS['secondary'], lw=1.5))
    ax.text(7.2, 6.3, 'NON', fontsize=9, fontweight='bold', color=COLORS['secondary'])

    ax.annotate('', xy=(2, 2.8), xytext=(2, 3.5), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))
    ax.annotate('', xy=(8, 4.5), xytext=(8, 5.3), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))

    # End arrows
    ax.plot([2, 2], [1.8, 0.8], color=COLORS['gray'], lw=1.5)
    ax.plot([2, 4.6], [0.8, 0.8], color=COLORS['gray'], lw=1.5)
    ax.annotate('', xy=(4.6, 0.8), xytext=(4.4, 0.8), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))

    ax.plot([8, 8], [3.5, 0.8], color=COLORS['gray'], lw=1.5)
    ax.plot([8, 5.4], [0.8, 0.8], color=COLORS['gray'], lw=1.5)
    ax.annotate('', xy=(5.4, 0.8), xytext=(5.6, 0.8), arrowprops=dict(arrowstyle='->', color=COLORS['gray'], lw=1.5))

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/conflict_detection_flow.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: conflict_detection_flow.png")


def create_technology_stack():
    """Create technology stack visualization"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 6))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 6)
    ax.axis('off')

    # Title
    ax.text(6, 5.5, 'Technologies Utilisees', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Technologies
    techs = [
        ('Java 17', 1.5, COLORS['primary'], 'Langage\nprincipal'),
        ('JAX-RS', 3.5, COLORS['secondary'], 'REST API\nJersey'),
        ('JAX-WS', 5.5, COLORS['accent'], 'SOAP\nServices'),
        ('RMI', 7.5, COLORS['purple'], 'Remote\nMethod'),
        ('MySQL', 9.5, COLORS['red'], 'Base de\ndonnees'),
    ]

    for name, x, color, desc in techs:
        # Circle
        circle = Circle((x, 3), 1, facecolor=color, edgecolor=COLORS['dark'], linewidth=2)
        ax.add_patch(circle)
        ax.text(x, 3.2, name, fontsize=11, ha='center', va='center', color='white', fontweight='bold')
        ax.text(x, 2.6, desc, fontsize=7, ha='center', va='center', color='white')

        # Port/info below
        if name == 'JAX-RS':
            ax.text(x, 1.5, 'Port 8081', fontsize=8, ha='center', color=COLORS['gray'])
        elif name == 'JAX-WS':
            ax.text(x, 1.5, 'Port 8080', fontsize=8, ha='center', color=COLORS['gray'])
        elif name == 'RMI':
            ax.text(x, 1.5, 'Port 1099', fontsize=8, ha='center', color=COLORS['gray'])
        elif name == 'MySQL':
            ax.text(x, 1.5, 'Port 3306', fontsize=8, ha='center', color=COLORS['gray'])

    # Connections
    for i in range(len(techs)-1):
        ax.annotate('', xy=(techs[i+1][1]-1, 3), xytext=(techs[i][1]+1, 3),
                    arrowprops=dict(arrowstyle='<->', color=COLORS['gray'], lw=1.5))

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/technology_stack.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: technology_stack.png")


def create_reservation_sequence():
    """Create reservation process sequence diagram"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 10))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 10)
    ax.axis('off')

    # Title
    ax.text(6, 9.5, 'Sequence de Reservation', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Actors/Components
    actors = [
        ('Client', 2, COLORS['primary']),
        ('REST API', 5, COLORS['secondary']),
        ('Service', 8, COLORS['accent']),
        ('Database', 11, COLORS['purple']),
    ]

    for name, x, color in actors:
        box = FancyBboxPatch((x-0.8, 8.5), 1.6, 0.7, boxstyle="round,pad=0.05",
                             facecolor=color, edgecolor=COLORS['dark'], linewidth=1.5)
        ax.add_patch(box)
        ax.text(x, 8.85, name, fontsize=10, ha='center', va='center', color='white', fontweight='bold')
        # Lifeline
        ax.plot([x, x], [8.5, 1], color=COLORS['gray'], linestyle='--', lw=1)

    # Messages
    messages = [
        (2, 5, 7.5, 'POST /reservations', COLORS['primary']),
        (5, 8, 6.8, 'checkAvailability()', COLORS['secondary']),
        (8, 11, 6.1, 'SELECT conflicts', COLORS['accent']),
        (11, 8, 5.4, 'return results', COLORS['purple']),
        (8, 5, 4.7, 'isAvailable: true', COLORS['accent']),
        (5, 8, 4, 'createReservation()', COLORS['secondary']),
        (8, 11, 3.3, 'INSERT reservation', COLORS['accent']),
        (11, 8, 2.6, 'return id', COLORS['purple']),
        (8, 5, 1.9, 'reservation object', COLORS['accent']),
        (5, 2, 1.2, 'HTTP 201 Created', COLORS['secondary']),
    ]

    for x1, x2, y, text, color in messages:
        ax.annotate('', xy=(x2, y), xytext=(x1, y),
                    arrowprops=dict(arrowstyle='->', color=color, lw=1.5))
        ax.text((x1+x2)/2, y+0.15, text, fontsize=8, ha='center', va='bottom', color=color)

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/reservation_sequence.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: reservation_sequence.png")


def create_ui_mockup():
    """Create UI mockup/wireframe"""
    fig, ax = plt.subplots(1, 1, figsize=(12, 8))
    ax.set_xlim(0, 12)
    ax.set_ylim(0, 8)
    ax.axis('off')

    # Title
    ax.text(6, 7.5, 'Interface Utilisateur - Apercu', fontsize=16, fontweight='bold',
            ha='center', color=COLORS['dark'])

    # Browser window
    browser = FancyBboxPatch((1, 0.5), 10, 6.5, boxstyle="round,pad=0.05",
                             facecolor='white', edgecolor=COLORS['gray'], linewidth=2)
    ax.add_patch(browser)

    # Browser header
    header = FancyBboxPatch((1, 6.3), 10, 0.7, boxstyle="round,pad=0.02",
                            facecolor=COLORS['light_blue'], edgecolor=COLORS['gray'], linewidth=1)
    ax.add_patch(header)
    ax.text(1.5, 6.65, 'localhost:3000/dashboard.html', fontsize=8, ha='left', va='center', color=COLORS['gray'])

    # Navigation
    nav = FancyBboxPatch((1.2, 5.5), 9.6, 0.6, boxstyle="round,pad=0.02",
                         facecolor=COLORS['primary'], edgecolor=COLORS['primary'], linewidth=1)
    ax.add_patch(nav)
    nav_items = ['Accueil', 'Reservations', 'Salles', 'Profil']
    for i, item in enumerate(nav_items):
        ax.text(2.5 + i*2.2, 5.8, item, fontsize=9, ha='center', va='center', color='white')

    # Sidebar
    sidebar = FancyBboxPatch((1.2, 0.7), 2.5, 4.6, boxstyle="round,pad=0.02",
                             facecolor=COLORS['light_blue'], edgecolor=COLORS['gray'], linewidth=1)
    ax.add_patch(sidebar)
    ax.text(2.45, 5, 'Menu', fontsize=10, ha='center', va='center', fontweight='bold')
    menu_items = ['Dashboard', 'Nouvelle Reservation', 'Mes Reservations', 'Administration']
    for i, item in enumerate(menu_items):
        ax.text(1.5, 4.3 - i*0.6, f'> {item}', fontsize=8, ha='left', va='center')

    # Main content
    main = FancyBboxPatch((3.9, 0.7), 6.7, 4.6, boxstyle="round,pad=0.02",
                          facecolor='white', edgecolor=COLORS['gray'], linewidth=1)
    ax.add_patch(main)
    ax.text(7.25, 5, 'Tableau de Bord', fontsize=12, ha='center', va='center', fontweight='bold', color=COLORS['primary'])

    # Stats boxes
    stats = [
        ('Reservations\nAujourd\'hui', 4.3, 3.8, '5', COLORS['secondary']),
        ('Salles\nDisponibles', 6.1, 3.8, '8', COLORS['primary']),
        ('En Attente', 7.9, 3.8, '2', COLORS['accent']),
    ]

    for label, x, y, value, color in stats:
        box = FancyBboxPatch((x, y-0.8), 1.5, 1.4, boxstyle="round,pad=0.05",
                             facecolor=color, edgecolor=color, linewidth=1)
        ax.add_patch(box)
        ax.text(x+0.75, y+0.2, value, fontsize=18, ha='center', va='center', color='white', fontweight='bold')
        ax.text(x+0.75, y-0.4, label, fontsize=7, ha='center', va='center', color='white')

    # Calendar area
    cal = FancyBboxPatch((4.1, 0.9), 6.3, 1.8, boxstyle="round,pad=0.02",
                         facecolor=COLORS['light_green'], edgecolor=COLORS['gray'], linewidth=1)
    ax.add_patch(cal)
    ax.text(7.25, 2.4, 'Calendrier des Reservations', fontsize=10, ha='center', va='center', fontweight='bold')
    ax.text(7.25, 1.5, '[Vue Calendrier Hebdomadaire]', fontsize=9, ha='center', va='center', color=COLORS['gray'])

    plt.tight_layout()
    plt.savefig(f'{OUTPUT_DIR}/ui_mockup.png', dpi=150, bbox_inches='tight',
                facecolor='white', edgecolor='none')
    plt.close()
    print("Created: ui_mockup.png")


if __name__ == '__main__':
    print("Generating diagrams...")
    print("-" * 40)

    create_client_server_architecture()
    create_module_structure()
    create_services_communication()
    create_er_diagram()
    create_conflict_detection_flow()
    create_technology_stack()
    create_reservation_sequence()
    create_ui_mockup()

    print("-" * 40)
    print(f"All diagrams saved to: {OUTPUT_DIR}")
