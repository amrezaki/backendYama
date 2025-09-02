# 🗄️ Guide : Afficher les Données XAMPP dans localhost:8080

## ✅ **Objectif** : Voir les données de XAMPP MySQL dans l'interface localhost:8080

### 🚀 **Étapes pour initialiser la base de données**

#### **1. Ouvrir phpMyAdmin**
- Allez sur : `http://localhost/phpmyadmin`
- Connectez-vous avec :
  - **Utilisateur** : `root`
  - **Mot de passe** : (laissez vide)

#### **2. Créer la base de données**
1. Cliquez sur "Nouvelle base de données"
2. Nommez-la : `backend_db`
3. Cliquez sur "Créer"

#### **3. Exécuter le script SQL**
1. Sélectionnez la base de données `backend_db`
2. Cliquez sur l'onglet "SQL"
3. Copiez et collez le contenu du fichier `init_database.sql`
4. Cliquez sur "Exécuter"

### 📊 **Données qui seront créées**

#### **👥 Utilisateurs (5)**
- **admin** (ADMIN) - admin@yama.com
- **john_doe** (USER) - john@example.com  
- **jane_smith** (USER) - jane@example.com
- **marie_dupont** (USER) - marie@example.com
- **pierre_martin** (USER) - pierre@example.com

#### **📦 Produits (10)**
- iPhone 15 Pro - 1199€
- MacBook Air M2 - 1499€
- AirPods Pro - 279€
- iPad Air - 699€
- Apple Watch Series 9 - 399€
- Samsung Galaxy S24 - 999€
- Dell XPS 13 - 1299€
- Sony WH-1000XM5 - 349€
- Microsoft Surface Pro - 899€
- Garmin Fenix 7 - 599€

#### **🛒 Commandes (10)**
- 6 commandes en attente (PENDING)
- 3 commandes terminées (COMPLETED)
- 1 commande annulée (CANCELLED)

### 🔍 **Vérifier les données dans localhost:8080**

#### **1. Page d'Accueil** : `http://localhost:8080`
- Cliquez sur "🏛️ Administration Yama - MySQL"
- Ou testez directement :
  - **Test API** : `http://localhost:8080/api/auth/test`
  - **Test MySQL** : `http://localhost:8080/api/database/test`
  - **Status DB** : `http://localhost:8080/api/database/status`

#### **2. Interface d'Administration** : `http://localhost:8080/admin-dashboard.html`
- **Dashboard** : Statistiques en temps réel
- **Utilisateurs** : Liste complète des utilisateurs
- **Produits** : Catalogue complet des produits
- **Commandes** : Toutes les commandes avec statuts

### 🎯 **Résultat Attendu**

Après avoir exécuté le script SQL, vous devriez voir dans localhost:8080 :

```
📊 Statistiques :
- Utilisateurs : 5
- Produits : 10
- Commandes : 10
- Commandes en attente : 6
```

### 🔧 **Dépannage**

#### **Si les données n'apparaissent pas :**

1. **Vérifiez XAMPP** :
   - MySQL doit être démarré
   - phpMyAdmin doit être accessible

2. **Vérifiez la base de données** :
   - La base `backend_db` doit exister
   - Les tables `users`, `products`, `orders` doivent exister

3. **Vérifiez le serveur** :
   - `http://localhost:8080/api/auth/test` doit répondre
   - `http://localhost:8080/api/database/test` doit afficher les statistiques

4. **Réinitialisez la base** :
   - Supprimez la base `backend_db`
   - Recréez-la et réexécutez le script SQL

### 🎉 **Résultat Final**

**Les données de XAMPP MySQL apparaîtront dans localhost:8080 !**

Vous pourrez :
- ✅ Voir tous les utilisateurs avec leurs rôles
- ✅ Voir tous les produits avec leurs prix et stock
- ✅ Voir toutes les commandes avec leurs statuts
- ✅ Gérer les données directement depuis l'interface web
- ✅ Voir les statistiques en temps réel

**localhost:8080 est maintenant connecté à vos données XAMPP !** 🚀
