🌸 AutiGuide – Plateforme intelligente d'accompagnement des enfants
<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?style=for-the-badge&logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot" />
  <img src="https://img.shields.io/badge/React-TypeScript-61DAFB?style=for-the-badge&logo=react" />
  <img src="https://img.shields.io/badge/MySQL-Database-4479A1?style=for-the-badge&logo=mysql" />
</p><p align="center">
  <strong>Une plateforme web intelligente dédiée au dépistage préliminaire, au suivi et à l'accompagnement personnalisé des enfants présentant des signes potentiels de troubles du spectre de l'autisme (TSA).</strong>
</p>📌 Présentation du projet
AutiGuide est une application web développée pour accompagner les parents dans l'observation et le suivi du développement de leurs enfants.

La plateforme propose des questionnaires adaptés à l'âge de chaque enfant afin de réaliser une évaluation préliminaire à partir des réponses fournies par les parents.

Grâce à l'intégration de l'intelligence artificielle, AutiGuide permet également de générer des plans d'accompagnement personnalisés, des recommandations et des activités adaptées aux besoins de chaque enfant.

La plateforme offre aussi un système de suivi quotidien permettant aux parents d'enregistrer et de consulter l'évolution de plusieurs indicateurs liés au sommeil, au comportement et à la communication.

L'objectif principal est de faciliter le suivi des enfants, d'aider les parents à mieux comprendre leurs besoins et de leur proposer des conseils pratiques pour les accompagner au quotidien.
⚠️ AutiGuide est un outil d'accompagnement et de dépistage préliminaire. Il ne remplace pas un diagnostic médical réalisé par un professionnel de santé.

🎯 Objectifs du projet
- Faciliter le dépistage préliminaire des signes potentiels du TSA.
- Proposer des questionnaires adaptés aux différentes tranches d'âge.
- Calculer automatiquement les scores à partir des réponses enregistrées.
- Classifier le niveau de risque selon les règles définies dans le backend.
- Générer des plans d'accompagnement personnalisés grâce à l'intelligence artificielle.
- Assurer un suivi quotidien de l'évolution de l'enfant.
- Centraliser les ressources éducatives destinées aux parents.
- Fournir aux administrateurs des outils de gestion et de visualisation des statistiques.
👥 Acteurs de l'application
👨‍👩‍👧 1. Espace Parent
Le parent peut :
- Créer un compte et se connecter à la plateforme.
- Ajouter et gérer plusieurs profils d'enfants.
- Consulter les questionnaires correspondant à l'âge de chaque enfant.
- Répondre aux questions et effectuer une évaluation préliminaire.
- Consulter les résultats et le niveau de risque.
- Visualiser les indicateurs liés aux différentes catégories d'évaluation.
- Générer et consulter des plans d'accompagnement personnalisés par l'IA.
- Enregistrer le suivi quotidien de l'enfant.
- Suivre le sommeil, le comportement, la communication et le nombre de crises.
- Consulter l'historique et l'évolution des évaluations.
- Accéder aux ressources et aux conseils éducatifs.
🛠️ 2. Espace Administrateur
L'administrateur dispose d'un espace de gestion lui permettant de :
- Consulter et gérer les utilisateurs.
- Gérer les profils des enfants.
- Ajouter, modifier et supprimer des questionnaires.
- Gérer les questions et leurs catégories.
- Administrer les ressources éducatives.
- Consulter les plans d'accompagnement générés.
- Accéder aux tableaux de bord et aux statistiques.
- Suivre les différentes données enregistrées sur la plateforme.
🔑 Comptes de démonstration
Les comptes suivants sont destinés à tester les deux espaces de l'application dans l'environnement de démonstration local.
👨‍👩‍👧 Compte Parent
Informations	Identifiants
E-mail	demo@autiguide.tn
Mot de passe	Demo@2027
Rôle	PARENT
🛠️ Compte Administrateur
Informations	Identifiants
E-mail	admin2@autiguide.tn
Mot de passe	Admin2@2027
Rôle	ADMIN
⚠️ Important : ces comptes ont été créés dans la base de données locale. Pour les utiliser sur une version hébergée en ligne, ils doivent aussi être créés dans la base de données de cette version. Ces identifiants sont réservés aux tests et ne doivent pas être utilisés avec des données réelles. Avant de publier le dépôt ou de déployer l'application, changez ces mots de passe et sécurisez les accès administrateur.

✨ Fonctionnalités principales
Fonctionnalité	Description
Authentification	Inscription et connexion des utilisateurs
Gestion des enfants	Création et gestion des profils des enfants
Questionnaires	Questionnaires adaptés aux tranches d'âge
Évaluation	Calcul automatique du score et classification du risque
Intelligence artificielle	Génération de plans et de recommandations personnalisés
Suivi quotidien	Enregistrement des indicateurs de développement
Historique	Consultation des résultats et de l'évolution
Ressources éducatives	Accès aux contenus et conseils destinés aux parents
Administration	Gestion des utilisateurs, questionnaires et ressources
Tableau de bord	Visualisation des statistiques de la plateforme
🤖 Intégration de l'intelligence artificielle
AutiGuide intègre un service d'intelligence artificielle afin de proposer un accompagnement plus personnalisé.

L'intelligence artificielle intervient notamment pour :
- Générer des plans d'accompagnement adaptés au profil de l'enfant.
- Proposer des activités éducatives selon son âge.
- Fournir des recommandations pratiques aux parents.
- Générer des conseils liés aux informations de suivi quotidien.
- Aider les parents à identifier des pistes d'accompagnement adaptées.
Séparation entre IA et logique métier :

Le calcul des scores et la classification du niveau de risque sont réalisés par le backend à partir des réponses enregistrées en base de données. L'intelligence artificielle intervient dans la génération des plans et des recommandations, et non dans le calcul du score.
🧰 Technologies utilisées
Frontend
- React
- TypeScript
- Vite
- React Router
- CSS
Backend
- Java (compilation ciblant Java 17)
- Spring Boot 3.2.5
- Spring Web
- Spring Data JPA
- Hibernate
- Spring Security
- Spring Validation
- Spring WebFlux
- Lombok 1.18.42
- Maven
- REST API
Base de données
- MySQL
- MySQL Connector/J
Intelligence artificielle
- Intégration d'un service d'intelligence artificielle pour la génération des plans d'accompagnement et des recommandations personnalisées.
Outils de développement
- IntelliJ IDEA
- Visual Studio Code
- Git
- GitHub
- Postman
🏗️ Architecture du projet
Le projet adopte une architecture séparant le frontend et le backend afin de faciliter la maintenance, l'évolution et la communication entre les différentes couches de l'application.
AutiGuide/
│
├── src/
│   └── main/
│       ├── java/com/autiguide/autiguide/
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── repository/
│       │   └── service/
│       │
│       └── resources/
│           └── application.properties
│
├── front/
│   ├── src/
│   │   ├── api/
│   │   ├── assets/
│   │   ├── components/
│   │   ├── data/
│   │   ├── pages/
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   └── vite.config.ts
│
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
Organisation du Backend
Package	Rôle
config	Configuration de l'application
controller	Gestion des endpoints REST
dto	Objets de transfert de données
entity	Entités représentant les tables de la base de données
exception	Gestion des exceptions
repository	Accès et communication avec la base de données
service	Logique métier de l'application
Organisation du Frontend
Dossier / fichier	Rôle
api	Communication avec le backend
assets	Images et ressources statiques
components	Composants réutilisables
data	Données utilisées par le frontend
pages	Pages de l'application
App.tsx	Configuration principale de l'application
main.tsx	Point d'entrée du frontend
⚙️ Installation et configuration
1. Prérequis
Avant de lancer le projet, assurez-vous d'avoir installé :
- JDK compatible avec la compilation Java 17.
- Maven (ou utiliser le Maven Wrapper fourni).
- Node.js et npm.
- MySQL Server.
- Git.
2. Cloner le dépôt
Ouvrir un terminal et exécuter :
git clone https://github.com/eya940/AutiGuide.git
cd AutiGuide
3. Configurer la base de données
Créer une base de données MySQL :
CREATE DATABASE autiguide_db;
Configurer ensuite les informations de connexion à MySQL dans le fichier :
src/main/resources/application.properties
Renseigner les paramètres nécessaires :
- URL de connexion à la base de données.
- Nom d'utilisateur MySQL.
- Mot de passe MySQL.
- Variables de configuration nécessaires au service d'intelligence artificielle.
Ne publiez jamais vos mots de passe ou vos clés API dans le dépôt GitHub.
4. Lancer le Backend
Depuis le dossier principal du projet :
.\mvnw.cmd spring-boot:run
Le backend sera accessible à l'adresse :
http://localhost:8082
5. Lancer le Frontend
Ouvrir un deuxième terminal, puis exécuter :
cd front
npm install
npm run dev
Le frontend sera accessible à l'adresse :
http://localhost:5173
🗄️ Base de données
AutiGuide utilise MySQL pour assurer le stockage et la gestion des données de l'application.

Les principales données gérées sont :
- Les utilisateurs et les administrateurs.
- Les profils des enfants.
- Les questionnaires et les questions.
- Les réponses aux questionnaires.
- Les résultats des évaluations.
- Les plans d'accompagnement personnalisés.
- Les suivis quotidiens.
- Les ressources éducatives.
Les informations affichées dans les différentes fonctionnalités sont récupérées depuis le backend et la base de données.
🔐 Sécurité et confidentialité
La sécurité et la confidentialité des données constituent des aspects importants du projet, notamment parce que la plateforme manipule des informations concernant les enfants.

Les bonnes pratiques à appliquer avant tout déploiement public comprennent :
- Le hachage des mots de passe avec BCrypt.
- La sécurisation des endpoints selon les rôles Parent et Admin.
- La validation des données reçues par l'API.
- La protection des informations personnelles des enfants.
- L'utilisation de variables d'environnement pour les identifiants et les clés API.
- La limitation de l'accès aux données selon les autorisations de chaque utilisateur.
🚀 Améliorations futures
Plusieurs évolutions peuvent être envisagées pour enrichir la plateforme :
- Déploiement de l'application sur un serveur accessible en ligne.
- Renforcement du système d'authentification et des autorisations.
- Amélioration des tableaux de bord et des statistiques.
- Enrichissement des fonctionnalités de suivi et de visualisation.
- Amélioration des recommandations personnalisées.
- Ajout de nouvelles ressources éducatives.
- Optimisation de l'expérience utilisateur.

Projet académique : AutiGuide
<p align="center">
  ⭐ Merci de consulter le dépôt AutiGuide !
</p>
