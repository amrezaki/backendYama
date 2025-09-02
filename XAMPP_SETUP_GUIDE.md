# 🗄️ Guide de Configuration XAMPP - Application Yama

## 📋 Prérequis

- XAMPP installé et configuré
- Java JDK 17 ou supérieur
- Maven installé

## 🚀 Configuration de la Base de Données

### 1. Démarrer XAMPP

1. Ouvrez XAMPP Control Panel
2. Démarrez **Apache** et **MySQL**
3. Vérifiez que les services sont en vert

### 2. Créer la Base de Données

#### Option A : Via phpMyAdmin
1. Ouvrez votre navigateur et allez sur `http://localhost/phpmyadmin`
2. Cliquez sur "Nouvelle base de données"
3. Nommez-la `backend_db`
4. Cliquez sur "Créer"

#### Option B : Via le Script SQL
1. Ouvrez phpMyAdmin
2. Cliquez sur "SQL"
3. Copiez et collez le contenu du fichier `database_init.sql`
4. Cliquez sur "Exécuter"

### 3. Vérifier la Configuration

Le fichier `application.properties` est déjà configuré pour XAMPP :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/backend_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=
```

## 🔧 Démarrage de l'Application

### 1. Démarrer le Serveur Backend

```bash
cd backend
./mvnw spring-boot:run
```

### 2. Vérifier la Connexion

Ouvrez votre navigateur et allez sur :
- `http://localhost:8080` - Page d'accueil
- `http://localhost:8080/xampp-admin.html` - Interface d'administration XAMPP

## 🎯 Utilisation de l'Interface d'Administration

### Interface XAMPP (`/xampp-admin.html`)

#### 📊 Dashboard
- **Statistiques en temps réel** : Utilisateurs, produits, commandes
- **Test de connexion** : Vérification de la base de données
- **Accès rapide** : Liens vers phpMyAdmin

#### 👥 Gestion des Utilisateurs
- **Visualisation** : Liste complète des utilisateurs
- **Rôles** : Affichage des rôles (USER/ADMIN)
- **Informations** : Email, téléphone, nom complet

#### 📦 Gestion des Produits
- **Catalogue** : Liste complète des produits
- **Détails** : Prix, stock, catégorie, description
- **Statut** : Produits actifs/inactifs

#### 🗄️ Base de Données
- **Configuration** : Paramètres de connexion XAMPP
- **Statistiques** : Métriques de la base de données
- **Accès direct** : Lien vers phpMyAdmin

## 🔍 Tests de Connexion

### Endpoints de Test

1. **Test API** : `http://localhost:8080/api/auth/test`
   ```json
   {
     "status": "success",
     "message": "Server is running!"
   }
   ```

2. **Test Base de Données** : `http://localhost:8080/api/database/test`
   ```json
   {
     "status": "success",
     "message": "Connexion à la base de données réussie",
     "database": "MySQL (XAMPP)",
     "statistics": {
       "users": 3,
       "active_products": 5,
       "orders": 8,
       "pending_orders": 3
     }
   }
   ```

3. **Status Base de Données** : `http://localhost:8080/api/database/status`
   ```json
   {
     "status": "connected",
     "database": "MySQL (XAMPP)",
     "url": "localhost:3306/backend_db",
     "message": "Base de données opérationnelle"
   }
   ```

## 📊 Structure de la Base de Données

### Tables Principales

#### `users`
- `id` : Identifiant unique
- `username` : Nom d'utilisateur
- `email` : Adresse email
- `password` : Mot de passe hashé
- `first_name` : Prénom
- `last_name` : Nom
- `telephone` : Numéro de téléphone
- `role` : Rôle (USER/ADMIN)
- `created_at` : Date de création
- `updated_at` : Date de modification

#### `products`
- `id` : Identifiant unique
- `name` : Nom du produit
- `description` : Description
- `price` : Prix
- `stock_quantity` : Quantité en stock
- `category` : Catégorie
- `image_url` : URL de l'image
- `active` : Statut actif/inactif
- `created_by_id` : ID de l'utilisateur créateur
- `created_at` : Date de création
- `updated_at` : Date de modification

#### `orders`
- `id` : Identifiant unique
- `user_id` : ID de l'utilisateur
- `product_id` : ID du produit
- `quantity` : Quantité commandée
- `total_amount` : Montant total
- `status` : Statut (PENDING/COMPLETED/CANCELLED)
- `order_date` : Date de commande
- `shipping_address` : Adresse de livraison
- `notes` : Notes

## 🛠️ Dépannage

### Problèmes Courants

#### 1. Erreur de Connexion à la Base de Données
**Symptôme** : Message "Impossible de se connecter à la base de données"

**Solutions** :
- Vérifiez que MySQL est démarré dans XAMPP
- Vérifiez que la base de données `backend_db` existe
- Vérifiez les paramètres dans `application.properties`

#### 2. Port 8080 Occupé
**Symptôme** : "Port 8080 was already in use"

**Solutions** :
```bash
# Identifier le processus
lsof -i :8080

# Tuer le processus
kill -9 <PID>
```

#### 3. Erreur de Compilation
**Symptôme** : Erreurs de compilation Maven

**Solutions** :
```bash
# Nettoyer et recompiler
./mvnw clean compile

# Redémarrer le serveur
./mvnw spring-boot:run
```

## 📱 Accès aux Interfaces

### URLs Principales

- **Page d'Accueil** : `http://localhost:8080`
- **Admin XAMPP** : `http://localhost:8080/xampp-admin.html`
- **Admin Dashboard** : `http://localhost:8080/admin-dashboard.html`
- **phpMyAdmin** : `http://localhost/phpmyadmin`

### Fonctionnalités Disponibles

✅ **Connexion à XAMPP MySQL**  
✅ **Gestion des utilisateurs**  
✅ **Gestion des produits**  
✅ **Gestion des commandes**  
✅ **Statistiques en temps réel**  
✅ **Interface d'administration complète**  
✅ **Tests de connexion**  
✅ **Accès à phpMyAdmin**  

## 🎉 Félicitations !

Votre application Yama est maintenant connectée à XAMPP et prête à gérer :
- 👥 **Utilisateurs** avec rôles et permissions
- 📦 **Produits** avec stock et catégories
- 🛒 **Commandes** avec statuts et suivi
- 📊 **Statistiques** en temps réel

L'interface d'administration XAMPP vous permet de gérer tous ces aspects directement depuis votre navigateur !
