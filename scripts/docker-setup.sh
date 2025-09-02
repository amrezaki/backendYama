#!/bin/bash

echo "🚀 Configuration Docker pour l'application Yama"
echo "================================================"

# Vérifier que Docker est installé
if ! command -v docker &> /dev/null; then
    echo "❌ Docker n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Vérifier que Docker Compose est installé
if ! command -v docker-compose &> /dev/null; then
    echo "❌ Docker Compose n'est pas installé. Veuillez l'installer d'abord."
    exit 1
fi

# Créer le répertoire nginx/ssl s'il n'existe pas
mkdir -p nginx/ssl

# Générer des certificats SSL auto-signés pour le développement
if [ ! -f nginx/ssl/cert.pem ] || [ ! -f nginx/ssl/key.pem ]; then
    echo "🔐 Génération des certificats SSL auto-signés..."
    openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
        -keyout nginx/ssl/key.pem \
        -out nginx/ssl/cert.pem \
        -subj "/C=FR/ST=IDF/L=Paris/O=Yama/OU=Dev/CN=localhost"
    echo "✅ Certificats SSL générés"
fi

# Arrêter les conteneurs existants
echo "🛑 Arrêt des conteneurs existants..."
docker-compose down

# Nettoyer les images et volumes (optionnel)
read -p "Voulez-vous nettoyer les images et volumes existants ? (y/N): " -n 1 -r
echo
if [[ $REPLY =~ ^[Yy]$ ]]; then
    echo "🧹 Nettoyage des images et volumes..."
    docker-compose down -v --rmi all
    docker system prune -f
fi

# Construire et démarrer les services
echo "🔨 Construction des images Docker..."
docker-compose build --no-cache

echo "🚀 Démarrage des services..."
docker-compose up -d

# Attendre que les services soient prêts
echo "⏳ Attente du démarrage des services..."
sleep 30

# Vérifier le statut des services
echo "📊 Statut des services:"
docker-compose ps

# Afficher les logs
echo "📋 Logs des services (Ctrl+C pour arrêter):"
docker-compose logs -f
