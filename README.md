# 🚀 Application Yama - E-commerce Mobile

Application mobile e-commerce complète avec backend Spring Boot et frontend Expo React Native.

## 📱 **Fonctionnalités**

- **Backend Spring Boot** : API REST complète avec authentification JWT
- **Frontend Expo** : Application mobile React Native
- **Gestion des produits** : CRUD complet avec images
- **Gestion des commandes** : Suivi et historique
- **Gestion des utilisateurs** : Inscription, connexion, profil
- **Gestion du stock** : Suivi des quantités en temps réel
- **Interface d'administration** : Dashboard complet pour la gestion
- **Base de données MySQL** : Stockage persistant des données

## 🏗️ **Architecture**

```
📱 Frontend (Expo) ←→ 🔧 Backend (Spring Boot) ←→ 🗄️ MySQL (XAMPP)
```

## 🚀 **Démarrage rapide**

### Option 1 : Démarrage classique
```bash
# Démarrer le backend
cd backend
./mvnw spring-boot:run

# Démarrer le frontend (nouveau terminal)
cd yama
npx expo start --tunnel
```

### Option 2 : Démarrage avec Docker
```bash
# Configuration automatique
chmod +x scripts/docker-setup.sh
./scripts/docker-setup.sh

# Ou configuration manuelle
docker-compose up -d --build
```

## 📋 **Prérequis**

- **Java 17+** (pour le backend)
- **Node.js 18+** (pour le frontend)
- **MySQL 8.0** (via XAMPP)
- **Expo CLI** (pour le développement mobile)
- **Docker** (optionnel, pour le déploiement)

## 🔧 **Configuration**

### Backend (Spring Boot)
- **Port** : 8082
- **Base de données** : MySQL sur localhost:3306
- **JWT** : Authentification sécurisée
- **Upload** : Gestion des images (max 5MB)

### Frontend (Expo)
- **Port** : 8081
- **Plateformes** : iOS, Android, Web
- **Navigation** : Drawer + Stack navigation
- **État** : Context API + AsyncStorage

## 🌐 **Endpoints API**

### Public
- `GET /api/public/products` - Liste des produits
- `GET /api/public/orders` - Commandes publiques
- `GET /api/public/users` - Utilisateurs publics

### Authentifiés
- `GET /api/stock/products` - Produits du stock personnel
- `PUT /api/stock/products/{id}/stock` - Mise à jour du stock

### Administration
- `GET /api/admin/products` - Gestion des produits
- `GET /api/admin/orders` - Gestion des commandes
- `GET /api/admin/users` - Gestion des utilisateurs

## 📱 **Utilisation mobile**

1. **Scanner le QR code** avec Expo Go
2. **S'inscrire/Se connecter** avec un compte
3. **Parcourir les produits** et les ajouter au panier
4. **Gérer le stock** de vos propres produits
5. **Suivre les commandes** et l'historique

## 🖥️ **Interface d'administration**

- **URL** : http://localhost:8082
- **Fonctionnalités** :
  - Gestion des produits (ajout, modification, suppression)
  - Suivi des commandes
  - Gestion des utilisateurs
  - Statistiques en temps réel

## 🐳 **Déploiement Docker**

Voir [README-Docker.md](README-Docker.md) pour la configuration complète Docker.

## 📊 **Structure du projet**

```
App-yama/
├── backend/                 # Backend Spring Boot
│   ├── src/                # Code source Java
│   ├── pom.xml             # Configuration Maven
│   └── Dockerfile          # Image Docker
├── yama/                   # Frontend Expo
│   ├── app/                # Composants React Native
│   ├── config/             # Configuration API
│   ├── services/           # Services métier
│   └── Dockerfile          # Image Docker
├── nginx/                  # Configuration Nginx
├── scripts/                # Scripts d'automatisation
├── docker-compose.yml      # Orchestration Docker
└── README.md               # Ce fichier
```

## 🔒 **Sécurité**

- **JWT** : Authentification sécurisée
- **Validation** : Contrôle des données d'entrée
- **CORS** : Configuration sécurisée
- **Rate limiting** : Protection contre les abus

## 🧪 **Tests**

```bash
# Tests backend
cd backend
./mvnw test

# Tests frontend
cd yama
npm test
```

## 📝 **Logs**

- **Backend** : `tail -f backend/backend.log`
- **Frontend** : `tail -f yama/frontend.log`
- **Docker** : `docker-compose logs -f`

## 🆘 **Dépannage**

### Problèmes courants
1. **Ports déjà utilisés** : Vérifier avec `lsof -i :8081`
2. **Base de données** : Vérifier XAMPP et la connexion MySQL
3. **QR code** : Installer `@expo/ngrok` si nécessaire

### Logs détaillés
```bash
# Backend
tail -f backend/backend.log

# Frontend
tail -f yama/frontend.log

# Docker
docker-compose logs -f
```

## 🤝 **Contribution**

1. Fork le projet
2. Créer une branche feature (`git checkout -b feature/AmazingFeature`)
3. Commit les changements (`git commit -m 'Add AmazingFeature'`)
4. Push vers la branche (`git push origin feature/AmazingFeature`)
5. Ouvrir une Pull Request

## 📄 **Licence**

Ce projet est sous licence MIT. Voir le fichier `LICENSE` pour plus de détails.

## 📞 **Support**

- **Issues** : [GitHub Issues](https://github.com/votre-username/App-yama/issues)
- **Documentation** : Voir les fichiers README dans chaque dossier
- **Wiki** : Documentation détaillée sur GitHub

---

**Développé avec ❤️ par l'équipe Yama**
