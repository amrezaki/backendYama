# 🐳 Déploiement Docker - Application Yama

Ce guide explique comment déployer l'application Yama complète avec Docker.

## 📋 Prérequis

- **Docker** (version 20.10+)
- **Docker Compose** (version 2.0+)
- **OpenSSL** (pour générer les certificats SSL)

## 🚀 Démarrage rapide

### 1. Configuration automatique
```bash
# Rendre le script exécutable
chmod +x scripts/docker-setup.sh

# Lancer la configuration automatique
./scripts/docker-setup.sh
```

### 2. Configuration manuelle
```bash
# Générer les certificats SSL
mkdir -p nginx/ssl
openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
    -keyout nginx/ssl/key.pem \
    -out nginx/ssl/cert.pem \
    -subj "/C=FR/ST=IDF/L=Paris/O=Yama/OU=Dev/CN=localhost"

# Construire et démarrer
docker-compose up -d --build
```

## 🏗️ Architecture des services

### Services inclus :
- **MySQL 8.0** : Base de données principale
- **Spring Boot Backend** : API REST (port 8082)
- **Expo Frontend** : Application mobile/web (port 8081)
- **Nginx** : Reverse proxy avec SSL (ports 80/443)
- **phpMyAdmin** : Gestion de la base de données (port 8080)

### Ports exposés :
- `80` : HTTP (redirection vers HTTPS)
- `443` : HTTPS (application principale)
- `8080` : phpMyAdmin
- `8081` : Frontend Expo
- `8082` : Backend API
- `3306` : MySQL

## 🔧 Configuration

### Variables d'environnement
Les variables d'environnement sont configurées dans `docker-compose.yml` :

```yaml
# Base de données
MYSQL_ROOT_PASSWORD: yama_root_password
MYSQL_DATABASE: backend_db
MYSQL_USER: yama_user
MYSQL_PASSWORD: yama_password

# Backend
SPRING_DATASOURCE_URL: jdbc:mysql://mysql:3306/backend_db
JWT_SECRET: yama_jwt_secret_key_very_long_and_secure
```

### Volumes persistants
- `mysql_data` : Données MySQL
- `backend_uploads` : Fichiers uploadés

## 📱 Utilisation

### 1. Accès à l'application
- **Application principale** : https://localhost
- **Interface admin** : https://localhost/admin
- **API Backend** : https://localhost/api
- **phpMyAdmin** : http://localhost:8080

### 2. Commandes utiles
```bash
# Voir les logs
docker-compose logs -f

# Voir le statut des services
docker-compose ps

# Redémarrer un service
docker-compose restart backend

# Arrêter tous les services
docker-compose down

# Arrêter et supprimer les volumes
docker-compose down -v
```

## 🛠️ Développement

### Mode développement
Utilisez `docker-compose.override.yml` pour le développement :

```bash
# Démarrer en mode développement
docker-compose -f docker-compose.yml -f docker-compose.override.yml up -d
```

### Hot reload
- **Backend** : Les modifications du code sont automatiquement rechargées
- **Frontend** : Expo détecte les changements et recharge l'application

## 🔒 Sécurité

### Production
Pour la production, modifiez :
- Mots de passe forts
- Certificats SSL valides
- Variables d'environnement sécurisées
- Configuration Nginx restrictive

### Développement
- Certificats SSL auto-signés
- Mots de passe simples
- Accès ouvert à phpMyAdmin

## 🐛 Dépannage

### Problèmes courants

#### 1. Ports déjà utilisés
```bash
# Vérifier les ports utilisés
lsof -i :8081
lsof -i :8082

# Arrêter les processus
kill -9 <PID>
```

#### 2. Problèmes de base de données
```bash
# Vérifier les logs MySQL
docker-compose logs mysql

# Se connecter à MySQL
docker-compose exec mysql mysql -u root -p
```

#### 3. Problèmes de build
```bash
# Nettoyer et reconstruire
docker-compose down
docker system prune -f
docker-compose build --no-cache
```

### Logs détaillés
```bash
# Logs d'un service spécifique
docker-compose logs -f backend
docker-compose logs -f frontend
docker-compose logs -f nginx
```

## 📊 Monitoring

### Health checks
- **Backend** : https://localhost/health
- **Frontend** : https://localhost
- **Database** : Via phpMyAdmin

### Métriques
```bash
# Utilisation des ressources
docker stats

# Espace disque
docker system df
```

## 🔄 Mise à jour

### Mise à jour de l'application
```bash
# Arrêter les services
docker-compose down

# Récupérer les dernières modifications
git pull

# Reconstruire et redémarrer
docker-compose up -d --build
```

### Mise à jour des images
```bash
# Mettre à jour les images
docker-compose pull

# Redémarrer avec les nouvelles images
docker-compose up -d
```

## 📝 Notes importantes

1. **Premier démarrage** : La base de données peut prendre du temps à initialiser
2. **Certificats SSL** : Les navigateurs afficheront un avertissement pour les certificats auto-signés
3. **Volumes** : Les données sont persistantes entre les redémarrages
4. **Réseau** : Tous les services communiquent via le réseau Docker interne

## 🆘 Support

En cas de problème :
1. Vérifiez les logs : `docker-compose logs -f`
2. Vérifiez le statut : `docker-compose ps`
3. Consultez la documentation Docker officielle
4. Vérifiez que tous les ports requis sont disponibles
