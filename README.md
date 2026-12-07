# Examen Systèmes Distribués – ENSET

Application bancaire distribuée de gestion des **bénéficiaires** et des **virements**, réalisée en architecture **micro-services** avec :

- **CQRS + Event Sourcing** avec Axon Framework (séparation commandes / requêtes, historique complet des événements) ;
- **Spring Cloud** : Config Server, Eureka, Gateway ;
- un **assistant IA** (Spring AI + OpenAI) qui interroge les données via le protocole **MCP** ;
- un **frontend Angular** qui passe uniquement par la Gateway.

Auteur : **Nawal El Aaraj**

---

## Architecture

```
                         ┌──────────────────────┐
                         │  Frontend Angular    │  :4200
                         └──────────┬───────────┘
                                    │ HTTP (CORS)
                         ┌──────────▼───────────┐
                         │   gateway-service    │  :8889  (Spring Cloud Gateway WebFlux)
                         └──────────┬───────────┘
              lb://BENEFICIARY-SERVICE │ lb://TRANSFER-SERVICE │ lb://CHAT-BOT-SERVICE
          ┌─────────────────────────┼──────────────────────────┐
┌─────────▼──────────┐   ┌──────────▼─────────┐   ┌────────────▼─────────┐
│ beneficiary-service│   │  transfer-service  │   │   chat-bot-service   │
│ :8081  CQRS + ES   │   │ :8082  CQRS + ES   │   │ :8083  Spring AI     │
│ + serveur MCP      │◄──┼── client MCP (SSE) ┼───┤ + client MCP         │
└─────────┬──────────┘   └──────────┬─────────┘   └──────────────────────┘
          │  commandes / événements │
          └────────────┬────────────┘
             ┌─────────▼─────────┐
             │   Axon Server     │  :8124 (gRPC) / :8024 (console)
             └───────────────────┘

  config-service :8888 (config centralisée, dossier config-repo)
  discovery-service :8761 (annuaire Eureka)
```

## Modules

| Module | Port | Rôle |
|---|---|---|
| `config-service` | 8888 | Config Server (profil `native`), lit le dossier `config-repo/` |
| `discovery-service` | 8761 | Annuaire Eureka |
| `gateway-service` | 8889 | Point d'entrée unique : routes vers les services et CORS pour Angular |
| `beneficiary-service` | 8081 | Bénéficiaires : CQRS, Event Sourcing (Axon), H2 et serveur MCP |
| `transfer-service` | 8082 | Virements : CQRS, Event Sourcing (Axon), H2 et serveur MCP |
| `chat-bot-service` | 8083 | Assistant bancaire IA (OpenAI `gpt-4o-mini`) et client MCP |
| `frontend-angular` | 4200 | Interface web (Angular, Bootstrap) |
| `config-repo/` | – | Fichiers de configuration servis par `config-service` |

## Technologies

Java 17, Spring Boot 3.5, Spring Cloud 2025.0, Axon Framework 4.11, Spring AI 1.0 (OpenAI, MCP), H2, Lombok, Angular 22, Bootstrap 5.

---

## Fonctionnalités

### beneficiary-service
- Un bénéficiaire a un nom, un prénom, un RIB et un type (`PHYSIQUE` ou `MORALE`).
- Règles métier : le nom et le prénom ne doivent pas être vides, et le **RIB doit contenir exactement 24 chiffres** (validation simulée d'un service distant).
- Côté commandes : `BeneficiaryAggregate`, qui produit `BeneficiaryCreatedEvent` et `BeneficiaryUpdatedEvent`.
- Côté requêtes : une projection dans H2.

### transfer-service
- Un virement a un bénéficiaire, un RIB source, un montant, une description, une date, un type (`NORMAL` ou `INSTANTANE`) et un statut.
- Règles métier : le **montant doit être supérieur à 100 DH**, et le **solde est suffisant** (solde simulé de 10 000 DH).
- Cycle de vie du statut :
  ```
  PENDING ──► EXECUTED
          ├─► REJECTED
          └─► CANCELED      (EXECUTED, REJECTED et CANCELED sont des états finaux)
  ```
  Toute autre transition lève `InvalidStatusTransitionException`.
- Test unitaire Axon : `TransferAggregateTest` (AggregateTestFixture).

### chat-bot-service (assistant IA)
- Un `ChatClient` Spring AI avec un prompt système en français, une mémoire de conversation et les outils MCP.
- Les outils MCP sont en **lecture seule** (partie Query uniquement) :
  - bénéficiaires : `listerBeneficiaires`, `chercherBeneficiaireParId`, `chercherBeneficiairesParNom` ;
  - virements : `listerVirements`, `chercherVirementParId`, `virementsParBeneficiaire`, `virementsParStatut`, `montantTotalVirements`.
- Chaque appel d'outil est tracé dans les logs (`>>> Outil MCP appele : ...`).

### Frontend Angular
- **Bénéficiaires** : formulaire de création et liste. Les erreurs (ex. RIB invalide) s'affichent dans une alerte rouge.
- **Virements** : formulaire de création, badges de statut colorés et boutons Exécuter / Rejeter / Annuler (seulement si le statut est `PENDING`).
- **Assistant IA** : interface de chat.

---

## Prérequis

| Outil | Version |
|---|---|
| JDK | 17 ou plus |
| Maven | 3.9 ou plus (ou le Maven intégré d'IntelliJ) |
| Docker | pour Axon Server |
| Node.js | 20 ou plus (testé avec Node 24) |
| Clé OpenAI | pour l'assistant IA |

### Clé OpenAI (à faire une seule fois)

La clé n'est **jamais** écrite dans le code ni dans le `config-repo`. Crée le fichier `chat-bot-service/secret.properties` (il est ignoré par Git) :

```properties
spring.ai.openai.api-key=sk-...
```

---

## Démarrage

> ⚠️ **L'ordre est important** : config, puis discovery, puis les services métier, puis la gateway, puis le chat-bot, puis le frontend.
> Lancer les commandes `java -jar` **depuis la racine du projet**, pour que `config-service` trouve le dossier `config-repo/`.

### 0. Compiler le projet

```bash
mvn clean install -DskipTests
```

### 1. Axon Server (Docker)

Première fois :

```bash
docker run -d --name axonserver -p 8024:8024 -p 8124:8124 axoniq/axonserver
```

Les fois suivantes :

```bash
docker start axonserver
```

Console : http://localhost:8024

### 2. config-service (port 8888)

```bash
java -jar config-service/target/config-service-0.0.1-SNAPSHOT.jar
```

Vérification : http://localhost:8888/beneficiary-service/default

### 3. discovery-service (port 8761)

```bash
java -jar discovery-service/target/discovery-service-0.0.1-SNAPSHOT.jar
```

Dashboard Eureka : http://localhost:8761

### 4. beneficiary-service (8081) et transfer-service (8082)

Dans deux terminaux :

```bash
java -jar beneficiary-service/target/beneficiary-service-0.0.1-SNAPSHOT.jar
java -jar transfer-service/target/transfer-service-0.0.1-SNAPSHOT.jar
```

### 5. gateway-service (port 8889)

```bash
java -jar gateway-service/target/gateway-service-0.0.1-SNAPSHOT.jar
```

### 6. chat-bot-service (port 8083)

À lancer **après** beneficiary-service et transfer-service, car il se connecte à leurs serveurs MCP au démarrage.

```bash
java -jar chat-bot-service/target/chat-bot-service-0.0.1-SNAPSHOT.jar
```

### 7. Frontend Angular (port 4200)

```bash
cd frontend-angular
npm install
npx ng serve
```

Ouvrir **http://localhost:4200**.

> Utilise `npx ng` plutôt que `ng` : `npx` prend la version d'Angular CLI du projet, et non une version globale peut-être trop ancienne.

### Depuis IntelliJ

On peut aussi lancer chaque classe `*Application` (clic droit, puis **Run**) dans le même ordre. Si `config-service` ne trouve pas sa configuration, mets le *Working directory* de la configuration de lancement sur la racine du projet.

---

## Endpoints principaux (via la Gateway : `http://localhost:8889`)

| Méthode | URL | Description |
|---|---|---|
| POST | `/commands/beneficiaries/create` | Créer un bénéficiaire |
| PUT | `/commands/beneficiaries/update/{id}` | Modifier un bénéficiaire |
| GET | `/commands/beneficiaries/eventStore/{id}` | Événements d'un bénéficiaire |
| GET | `/query/beneficiaries/all` | Liste des bénéficiaires |
| GET | `/query/beneficiaries/{id}` | Un bénéficiaire |
| POST | `/commands/transfers/create` | Créer un virement |
| PUT | `/commands/transfers/{id}/execute` | Exécuter un virement |
| PUT | `/commands/transfers/{id}/reject` | Rejeter un virement (body : `{"raison": "..."}`) |
| PUT | `/commands/transfers/{id}/cancel` | Annuler un virement |
| GET | `/commands/transfers/eventStore/{id}` | Événements d'un virement |
| GET | `/query/transfers/all` | Liste des virements |
| GET | `/query/transfers/{id}` | Un virement |
| GET | `/query/transfers/beneficiary/{beneficiaryId}` | Virements d'un bénéficiaire |
| GET | `/chat?query=...` | Question à l'assistant IA |

Le discovery locator est aussi actif : `http://localhost:8889/beneficiary-service/query/beneficiaries/all`.

Endpoint de test de la configuration centralisée : `GET http://localhost:8081/config/message`.

Des exemples prêts à exécuter (IntelliJ HTTP Client) se trouvent dans :
`beneficiary-service/requests.http`, `transfer-service/requests.http`, `chat-bot-service/requests.http` et `gateway-service/requests.http`.

### Exemples

```bash
# Créer un bénéficiaire
curl -X POST http://localhost:8889/commands/beneficiaries/create \
  -H "Content-Type: application/json" \
  -d '{"nom":"El Aaraj","prenom":"Nawal","rib":"123456789012345678901234","type":"PHYSIQUE"}'

# Demander à l'assistant IA
curl "http://localhost:8889/chat?query=Quels%20sont%20les%20virements%20en%20attente%20%3F"
```

---

## Tests

```bash
mvn -pl transfer-service test
```

Ce test unitaire Axon vérifie :
- la création valide ;
- le refus d'un montant invalide ;
- la transition `PENDING → EXECUTED` autorisée ;
- la transition `EXECUTED → CANCELED` refusée.

---

## Outils de diagnostic

| Outil | URL |
|---|---|
| Console Axon Server | http://localhost:8024 |
| Dashboard Eureka | http://localhost:8761 |
| Console H2 bénéficiaires | http://localhost:8081/h2-console (JDBC : `jdbc:h2:mem:beneficiary-db`) |
| Console H2 virements | http://localhost:8082/h2-console (JDBC : `jdbc:h2:mem:transfer-db`) |
| Actuator | `http://localhost:<port>/actuator` |

## Remarques

- **Cohérence éventuelle (CQRS)** : la projection est mise à jour de façon asynchrone après une commande. Le frontend recharge donc les listes 500 ms après chaque action.
- **Event Sourcing** : les bases H2 sont en mémoire, mais les événements sont conservés dans Axon Server. Au redémarrage, Axon les rejoue et reconstruit les projections : les données ne sont pas perdues.
- **Recharger la configuration sans redémarrer** : modifier un fichier du `config-repo/`, puis appeler `POST http://localhost:8081/actuator/refresh`.
