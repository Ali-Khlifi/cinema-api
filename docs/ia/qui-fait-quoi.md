# Qui fait quoi — assistant IA

Ce fichier grandit à chaque étape. On ajoute le flux et le rôle des briques au fur et à mesure.

---

## Étape 1 — tools

### Flux

```
┌──────────────────────┐
│  Utilisateur         │
│  pose une question   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  cinema-api          │
│  (controller)        │
│  reçoit la question  │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Spring AI           │
│  relais vers le      │
│  modèle              │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐         ┌──────────────────────┐
│  Modèle              │────────►│  Tool Java           │
│  comprend            │         │  getShowtimesForDate │
│  demande un tool     │◄────────│  lit les séances     │
│  si besoin           │         └──────────┬───────────┘
└──────────┬───────────┘                    │
           │                                ▼
           │                     ┌──────────────────────┐
           │                     │  Postgres            │
           │                     │  films, salles,      │
           │                     │  séances             │
           │                     └──────────────────────┘
           │
           ▼
┌──────────────────────┐
│  Modèle              │
│  rédige la réponse   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Spring AI           │
│  ramène la réponse   │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  cinema-api          │
│  (controller)        │
│  renvoie la réponse  │
└──────────┬───────────┘
           │
           ▼
┌──────────────────────┐
│  Utilisateur         │
│  lit la réponse      │
└──────────────────────┘
```

Si la question ne porte pas sur les séances, le modèle répond sans passer par le tool ni par Postgres.

### Qui fait quoi

```
┌──────────────────────┐  ┌──────────────────────┐  ┌──────────────────────┐
│  Utilisateur         │  │  cinema-api          │  │  Spring AI           │
│  Pose la question.   │  │  (controller)        │  │  Relais API ↔ modèle │
│  Lit la réponse.     │  │  Reçoit la question. │  │  Déclare les tools.  │
│                      │  │  Orchestre l’appel.  │  │  Exécute le tool.    │
│                      │  │  Renvoie la réponse. │  │  Ramène la réponse.  │
└──────────────────────┘  └──────────────────────┘  └──────────────────────┘

┌──────────────────────┐  ┌──────────────────────┐  ┌──────────────────────┐
│  Modèle              │  │  Tool                │  │  Postgres            │
│  Comprend.           │  │  Fonction Java.      │  │  Films, salles,      │
│  Demande un tool.    │  │  Le modèle demande.  │  │  séances.            │
│  Rédige la réponse.  │  │  L’API exécute.      │  │  Invisible au modèle.│
│  Ne lit pas la base. │  │                      │  │                      │
└──────────────────────┘  └──────────────────────┘  └──────────────────────┘
```

---

## Étape 2 — RAG

```
┌──────────────────────┐
│  RAG                 │
│  À alimenter.        │
│  Recherche dans les  │
│  synopsis.           │
└──────────────────────┘
```
