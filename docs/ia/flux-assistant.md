# Flux de l’assistant IA

## Objectif

L’utilisateur pose une question dans l’interface. L’interface appelle `cinema-api`. L’API renvoie une réponse. L’utilisateur lit cette réponse.

Aujourd’hui l’interface de test est la collection Bruno **Assistant-API**. Cette collection est indépendante : elle obtient elle-même le jeton, puis elle pose la question. L’écran Angular viendra plus tard.

Endpoint : `POST /api/assistant/ask`  
Corps : `{ "question": "..." }`  
Réponse : `{ "answer": "..." }`

---

## Architecture globale

```
┌──────────────────────┐
│  Utilisateur         │
│  pose une question   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Interface           │
│  Bruno Assistant-API │
└──────────┬───────────┘
           │  1. login  → JWT
           │  2. POST /api/assistant/ask + JWT
           ▼
┌──────────────────────┐         ┌──────────────────────┐
│  cinema-api          │────────►│  OpenAI              │
│  Spring Security     │         │  gpt-5.4-mini        │
│  AssistantIaController│◄───────│                      │
│  AssistantIaService   │         └──────────────────────┘
│  ChatClient          │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Interface           │
│  affiche answer      │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Utilisateur         │
│  lit la réponse      │
└──────────────────────┘
```

À l’étape 2, `cinema-api` n’appelait pas Postgres.  
À l’étape 3, `AssistantIaShowtimeService` lit les séances, puis OpenAI rédige avec ces lignes.

---

## Collection Bruno Assistant-API

La collection se suffit à elle-même.

```
Assistant-API
├── 1. user-connexion     → Keycloak, récupère le JWT
├── 2. ask                → question sans horaires
└── 3. ask-showtimes      → question sur les séances du jour
```

Variables de l’environnement `dev` :

| Variable | Rôle |
|---|---|
| `base_keycloak_url` | `http://localhost:8088` |
| `base_url` | `http://localhost:8082` |
| `access_token` | rempli automatiquement après `user-connexion` |

Le mot de passe Keycloak n’est pas dans Git. Il est lu depuis `bruno/collections/Assistant-API/.env` :

```
KEYCLOAK_PASSWORD=********
```

Ordre de test :

1. Ouvrir Assistant-API, environnement `dev`.
2. Lancer `user-connexion`.
3. Lancer `ask`.
4. Lire `answer` dans la réponse.

Sans jeton valide, l’API répond 401.

---

## Parcours — étape 2

Le modèle rédige. Il ne lit pas les séances.

```
┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 1 : L’UTILISATEUR POSE LA QUESTION                         │
└────────────────────────────────────────────────────────────────────┘

Utilisateur
    │
    └─ Interface Bruno : requête ask
       └─ question = "Explique en une phrase ce qu'est une séance de cinéma."


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 2 : L’INTERFACE OBTIENT LE JETON                           │
└────────────────────────────────────────────────────────────────────┘

Assistant-API / user-connexion
    │
    ├─ POST http://localhost:8088/realms/cinemas-app/protocol/openid-connect/token
    │
    └─ Keycloak renvoie access_token
       └─ Bruno garde ce jeton pour la requête ask


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 3 : L’INTERFACE APPELLE L’API                              │
└────────────────────────────────────────────────────────────────────┘

Assistant-API / ask
    │
    └─ POST http://localhost:8082/api/assistant/ask
       ├─ Header : Authorization: Bearer <access_token>
       └─ Body   : { "question": "..." }


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 4 : L’API VÉRIFIE LE JETON                                 │
└────────────────────────────────────────────────────────────────────┘

Spring Security
    │
    ├─ jeton absent ou invalide → 401, stop
    │
    └─ jeton valide → AssistantIaController


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 5 : L’API APPELLE LE MODÈLE                                │
└────────────────────────────────────────────────────────────────────┘

AssistantIaController
    │
    └─ AssistantIaService
           │
           └─ ChatClient (Spring AI)
                  │
                  ├─ consigne : répondre en français, pas d’accès aux séances
                  ├─ question de l’utilisateur
                  │
                  └─ OpenAI
                         │
                         └─ phrase générée


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 6 : L’UTILISATEUR LIT LA RÉPONSE                           │
└────────────────────────────────────────────────────────────────────┘

OpenAI
    │
    └─ ChatClient récupère le texte
           │
           └─ cinema-api répond { "answer": "..." }
                  │
                  └─ Bruno affiche la réponse
                         │
                         └─ Utilisateur lit answer
```

À l’étape 2, pour « quels films aujourd’hui ? », le modèle n’avait pas les séances.

---

## Parcours — étape 3

Le modèle demande. `cinema-api` lit la base. Le modèle rédige avec le résultat. Lecture seulement.

```
┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 1 À 4 : IDENTIQUES À L’ÉTAPE 2                             │
└────────────────────────────────────────────────────────────────────┘

Utilisateur
    → Interface Bruno
    → user-connexion, puis ask
    → cinema-api vérifie le JWT


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 5 : LE MODÈLE DEMANDE LE TOOL                              │
└────────────────────────────────────────────────────────────────────┘

ChatClient
    │
    └─ OpenAI reçoit la question + la description du tool
           │
           └─ OpenAI ne rédige pas encore
                  └─ il demande : appelle le tool séances, avec une date


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 6 : L’API LIT LES SÉANCES                                  │
└────────────────────────────────────────────────────────────────────┘

Spring AI exécute le tool dans cinema-api
    │
    └─ FilmProjectionService.findByDate(date)
           │
           └─ Postgres
                  │
                  └─ le tool renvoie : titre, date, heure, salle


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 7 : LE MODÈLE RÉDIGE AVEC CES LIGNES                       │
└────────────────────────────────────────────────────────────────────┘

ChatClient
    │
    └─ OpenAI reçoit les séances
           │
           └─ phrase finale, basée sur ces lignes


┌────────────────────────────────────────────────────────────────────┐
│  ÉTAPE 8 : L’UTILISATEUR LIT LA RÉPONSE                           │
└────────────────────────────────────────────────────────────────────┘

cinema-api
    │
    └─ { "answer": "..." }
           │
           └─ Bruno affiche la réponse
                  │
                  └─ Utilisateur lit answer
```

Si la question ne porte pas sur les séances, le modèle répond sans appeler le tool.

---

## Qui fait quoi

| Élément | Rôle |
|---|---|
| Utilisateur | Pose la question, lit la réponse |
| Assistant-API | Interface de test, indépendante |
| Keycloak | Délivre le JWT |
| cinema-api | Vérifie le jeton, orchestre l’appel |
| Spring AI | Tunnel vers le modèle, et plus tard vers le tool |
| OpenAI | Comprend la question et rédige |
| Tool séances | Étape 3 : lit les séances du jour |
| Postgres | Étape 3 : source des horaires |
