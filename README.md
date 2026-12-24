# TaskFlow

TaskFlow est un gestionnaire de tâches de type Kanban, avec une IA qui aide à démarrer un projet : on écrit un objectif, elle propose des tâches, et on garde celles qu'on veut.

Projet personnel full-stack réalisé avec Angular, Spring Boot et PostgreSQL.

![La page Mes projets](docs/projets.png)

![La fenêtre pour modifier une tâche](docs/tache.png)

## Fonctionnalités

- **Compte** : inscription, connexion par JWT et modification du profil
- **Projets** : création à partir d'un modèle (examen, projet logiciel, déménagement) et barre d'avancement
- **Tableau Kanban** : glisser-déposer entre « À faire », « En cours » et « Terminé »
- **Tâches** : description, priorité, date limite et signalement des retards
- **IA** : proposition de tâches avec Google Gemini, à valider avant l'ajout
- **Accès privé** : chaque utilisateur ne voit que ses propres projets et tâches

## Technologies

| Partie | Outils |
|---|---|
| Frontend | Angular 22, TypeScript, Angular Material |
| Backend | Java 21, Spring Boot 4, Spring Security, Spring Data JPA |
| Base de données | PostgreSQL 16, migrations Flyway |
| IA | API Google Gemini |
| Tests | JUnit et Mockito, Vitest |
| Outils | Docker Compose, Swagger, Git |

## Architecture

```mermaid
flowchart LR
    A[Angular] -->|API REST + JWT| B[Spring Boot]
    B --> C[(PostgreSQL)]
    B -->|clé gardée côté serveur| D[Google Gemini]
```

## Choix techniques

- **La clé Gemini reste dans le backend.** Le navigateur ne la voit jamais, et elle est lue depuis une variable d'environnement.
- **L'IA propose, l'utilisateur décide.** Aucune tâche n'est enregistrée sans validation.
- **La réponse de l'IA suit un format imposé** (une liste JSON), et les erreurs du service sont traduites en messages clairs.
- **L'avancement est calculé en une seule requête** avec `GROUP BY`, pour éviter le problème N+1.
- **La création d'un projet avec un modèle est transactionnelle** : le projet et toutes ses tâches, ou rien.

## Lancer le projet

Il faut Java 21, Node.js, npm et Docker.

```bash
git clone https://github.com/5pykj46mdn-wq/taskflow.git
cd taskflow
```

**1. La base de données**

```bash
docker compose up -d
```

**2. Le backend**

La clé Gemini est facultative : sans elle, tout fonctionne sauf les propositions de l'IA. Elle se crée sur [Google AI Studio](https://aistudio.google.com/apikey) et se range dans la variable `GEMINI_API_KEY`.

```bash
cd backend
./mvnw spring-boot:run
```

Sous Windows : `.\mvnw spring-boot:run`

**3. Le frontend**, dans un autre terminal, depuis la racine du projet

```bash
cd frontend
npm install
npm start
```

L'application est sur http://localhost:4200 et la documentation de l'API sur http://localhost:8080/swagger-ui.html.

## Variables d'environnement

| Nom | Rôle | Obligatoire |
|---|---|---|
| `GEMINI_API_KEY` | Active les propositions de l'IA | Non |
| `JWT_SECRET` | Signe les jetons de connexion | Oui en production |

## Prochaines étapes

- Intégration continue avec GitHub Actions
- Déploiement sur AWS

## Autrice

**Balkis Barhoumi**, étudiante en génie logiciel à ESPRIT

[LinkedIn](https://linkedin.com/in/balkis-barhoumi-147a39225)
