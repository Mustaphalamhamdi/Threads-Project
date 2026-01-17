#!/bin/bash
cd "$(dirname "$0")"

echo "=============================================="
echo "   Room Reservation System - Web Interface"
echo "=============================================="
echo ""
echo "Starting web server on http://localhost:3000"
echo ""
echo "Make sure the backend server is running first!"
echo "(Run ./run-server.sh in another terminal)"
echo ""
echo "Press Ctrl+C to stop the web server."
echo "=============================================="
echo ""

cd web
python3 -m http.server 3000
