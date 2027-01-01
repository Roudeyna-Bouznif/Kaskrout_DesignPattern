# 🥪 Kaskrout Express

Jeu Java (web + console) — projet Design Patterns : **Singleton • State • Decorator • Composite**.

Tu tiens un stand de kaskrout tounsi. Lis la commande, prépare les kaskrouts ingrédient par ingrédient,
pose-les sur le plateau avec les boissons, et **sers avant que le client ne s'énerve**. La journée dure **2 min 30**.

## 💰 Le score (une seule règle)
**Score = somme des dinars encaissés = prix de chaque commande servie + pourboire.**

| Humeur du client au moment où tu sers | Pourboire |
|---|---|
| 😊 Patient (patience > 60 %) | +30 % |
| 😐 Pressé (≤ 60 %) | +10 % |
| 😡 Énervé (≤ 25 %) | +0 % |
| 🚪 Parti (0 %) | il ne paie rien |

Exemple : commande à 3,00 DT servie à un client 😊 → 3,00 + 0,90 = **3,90 DT**.
Erreur de plateau : le client perd 8 s de patience (et s'il est 😡, il part directement).

### Prix
Pain 0,50 · 🌶️ Harissa +0,20 · 🐟 Thon +1,50 · 🥚 Œuf +0,50 · 🍟 Frites +0,80 · 🫒 Olives +0,30 · 🧀 Fromage +0,70
🍋 Citronnade 1,50 · 🥤 Boga 1,20 · 💧 Eau 0,50 · 📦 Menu Étudiant (kaskrout + boisson) : −10 %

## 🌐 Lancer la version web (recommandée)
**Double-clic sur `lancer-web.bat`** → compile, démarre le serveur et ouvre **http://localhost:8765**.
Ne ferme pas la fenêtre noire pendant que tu joues.

**Avec IntelliJ** : File → Open → dossier `KaskroutExpress` · Project Structure → SDK 21 ·
clic droit sur `src` → Mark Directory as → Sources Root · ouvrir `web/ServeurWeb.java` → ▶ Run.
Puis ouvrir http://localhost:8765 dans le navigateur.

Raccourcis clavier : `1`–`6` ingrédients · `N` nouveau pain · `P` poser sur le plateau · `Espace` servir.

## 💻 Version console
Double-clic sur `lancer.bat` (ou ▶ sur `Main.java`). Chaque action prend 3 secondes.

## Les 4 patrons et le problème qu'ils résolvent
| Patron | Classes | Problème du jeu | À l'écran |
|---|---|---|---|
| **Singleton** | `moteur.Caisse` | Une seule caisse (dinars, chrono, clients servis/partis, journal) accessible partout via `getInstance()`. | Bandeau bleu en haut |
| **State** | `client.EtatClient`, `EtatClientAbstrait`, `ClientPatient`, `ClientPresse`, `ClientEnerve`, `ClientParti` ; contexte `Client` | Le pourboire et la réaction à une erreur dépendent de l'humeur, **sans if/switch dans `Client`**. | Visage du client, barre de patience |
| **Decorator** | `kaskrout.Kaskrout`, `Pain`, `IngredientDecorator`, `Harissa`, `Thon`, `Oeuf`, `Frites`, `Olives`, `Fromage` | Chaque ingrédient **enveloppe** le kaskrout et ajoute son prix : toutes les combinaisons sans une classe par sandwich. | Le sandwich qui monte + la ligne `new Olives(new Thon(new Pain()))` |
| **Composite** | `produit.Produit`, `Boisson` (feuille), `Plateau` (composite), `Menu` | Commande = kaskrouts + boissons + menus (eux-mêmes composés). `getPrix()` marche sur un article comme sur toute la commande. | Le ticket et le plateau |

## Organisation
```
src/com/kaskrout/
  moteur/Caisse.java            ← Singleton
  client/…                      ← State
  kaskrout/…                    ← Decorator
  produit/…                     ← Composite
  Partie.java                   ← orchestre une journée (console + web)
  Main.java                     ← version console
  web/ServeurWeb.java           ← serveur HTTP du JDK + API JSON
web/index.html, style.css, app.js  ← le front
```
API : `POST /api/nouvelle` · `GET /api/etat` · `POST /api/tick` · `POST /api/action?type=pain|ingredient&nom=Thon|poser|boisson&nom=Boga|jeter|servir`

## Scripts Windows
`trouver-java.bat` cherche un JDK (Program Files\Java\jdk-*, JAVA_HOME, Adoptium, Android Studio, IntelliJ, PATH) ·
`compiler.bat` compile avec `javac -sourcepath src` · `lancer-web.bat` / `lancer.bat` lancent le jeu.

Commande manuelle (depuis le dossier du projet) :
```
"C:\Program Files\Java\jdk-21\bin\javac.exe" -encoding UTF-8 -d out -sourcepath src src\com\kaskrout\Main.java src\com\kaskrout\web\ServeurWeb.java
"C:\Program Files\Java\jdk-21\bin\java.exe" -cp out com.kaskrout.web.ServeurWeb
```

## Diagramme de classes
Image : `diagramme_classes.png` · Source PlantUML : `diagramme_classes.puml`

```plantuml
@startuml KaskroutExpress
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
hide empty members

package moteur {
  class Caisse <<Singleton>> {
    - {static} instance : Caisse
    + {static} DUREE_JOURNEE : int = 150
    - dinars : double
    - clientsServis : int
    - clientsPartis : int
    - tempsRestant : int
    - meilleurPourboire : double
    - journal : List<String>
    - hasard : Random
    - Caisse()
    + {static} getInstance() : Caisse
    + reinitialiser() : void
    + tick(secondes : int) : void
    + estFermee() : boolean
    + encaisser(prix : double, pourboire : double) : void
    + clientParti() : void
    + log(message : String) : void
    + getChrono() : String
    + getDinars() : double
    + getClientsServis() : int
    + getClientsPartis() : int
    + getTempsRestant() : int
    + getMeilleurPourboire() : double
    + getJournal() : List<String>
    + getHasard() : Random
  }
}

package produit {
  interface Produit <<Component (Composite)>> {
    + getNom() : String
    + getPrix() : double
    + getDescription() : String
    + getEnfants() : List<Produit>
    + collecterSignatures(signatures : List<String>) : void
  }
  class Boisson <<Leaf>> {
    - nom : String
    - prix : double
    + Boisson(nom : String, prix : double)
    + getNom() : String
    + getPrix() : double
    + getDescription() : String
    + collecterSignatures(signatures : List<String>) : void
  }
  class Plateau <<Composite>> {
    - nom : String
    - enfants : List<Produit>
    + Plateau(nom : String)
    + ajouter(p : Produit) : void
    + vider() : void
    + estVide() : boolean
    + getNom() : String
    + getEnfants() : List<Produit>
    + getPrix() : double
    + getDescription() : String
    + collecterSignatures(signatures : List<String>) : void
    + signatures() : List<String>
  }
  class Menu {
    + {static} REDUCTION : double = 0.10
    + Menu()
    + getPrix() : double
  }
  Produit <|.. Boisson
  Produit <|.. Plateau
  Plateau <|-- Menu
  Plateau o--> "0..*" Produit : enfants
}

package kaskrout {
  interface Kaskrout <<Component (Decorator)>> {
    + getIngredients() : List<String>
    + getNom() : String
    + collecterSignatures(signatures : List<String>) : void
  }
  class Pain <<ConcreteComponent>> {
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  abstract class IngredientDecorator <<Decorator>> {
    # enveloppe : Kaskrout
    # IngredientDecorator(enveloppe : Kaskrout)
    + getEnveloppe() : Kaskrout
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
    # avec(ingredient : String) : List<String>
  }
  class Harissa {
    + Harissa(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  class Thon {
    + Thon(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  class Oeuf {
    + Oeuf(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  class Frites {
    + Frites(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  class Olives {
    + Olives(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  class Fromage {
    + Fromage(k : Kaskrout)
    + getPrix() : double
    + getDescription() : String
    + getIngredients() : List<String>
  }
  Kaskrout <|.. Pain
  Kaskrout <|.. IngredientDecorator
  IngredientDecorator o--> "1" Kaskrout : enveloppe
  IngredientDecorator <|-- Harissa
  IngredientDecorator <|-- Thon
  IngredientDecorator <|-- Oeuf
  IngredientDecorator <|-- Frites
  IngredientDecorator <|-- Olives
  IngredientDecorator <|-- Fromage
}
Produit <|-- Kaskrout

package client {
  class Client <<Context (State)>> {
    - nom : String
    - commande : Plateau
    - patienceMax : int
    - patience : double
    - etat : EtatClient
    + Client(nom : String, commande : Plateau, patienceMax : int)
    + attendre() : void
    + estParti() : boolean
    + recevoir(plateau : Plateau) : boolean
    + changerEtat(nouvel : EtatClient) : void
    + retirerPatience(secondes : double) : void
    + ratioPatience() : double
    + getNom() : String
    + getCommande() : Plateau
    + getEtat() : EtatClient
    + getPatience() : double
    + getPatienceMax() : int
  }
  interface EtatClient <<State>> {
    + attendre(c : Client) : void
    + mauvaisPlateau(c : Client) : void
    + tauxPourboire() : double
    + estParti() : boolean
    + getNom() : String
    + getEmoji() : String
  }
  abstract class EtatClientAbstrait {
    + {static} PENALITE_ERREUR : int = 8
    + attendre(c : Client) : void
    + mauvaisPlateau(c : Client) : void
    + estParti() : boolean
    # verifierSeuils(c : Client) : void
  }
  class ClientPatient {
    + tauxPourboire() : double
    + getNom() : String
    + getEmoji() : String
  }
  class ClientPresse {
    + tauxPourboire() : double
    + getNom() : String
    + getEmoji() : String
  }
  class ClientEnerve {
    + mauvaisPlateau(c : Client) : void
    + tauxPourboire() : double
    + getNom() : String
    + getEmoji() : String
  }
  class ClientParti {
    + attendre(c : Client) : void
    + mauvaisPlateau(c : Client) : void
    + tauxPourboire() : double
    + estParti() : boolean
    + getNom() : String
    + getEmoji() : String
  }
  EtatClient <|.. EtatClientAbstrait
  EtatClient <|.. ClientParti
  EtatClientAbstrait <|-- ClientPatient
  EtatClientAbstrait <|-- ClientPresse
  EtatClientAbstrait <|-- ClientEnerve
  Client --> "1" EtatClient : etat
  EtatClient ..> Client : modifie
}
Client --> "1" Plateau : commande

class Partie {
  + {static} INGREDIENTS : Map<String, UnaryOperator<Kaskrout>>
  + {static} PRIX_INGREDIENTS : Map<String, Double>
  + {static} BOISSONS : Map<String, Double>
  - {static} PRENOMS : String[]
  - caisse : Caisse
  - hasard : Random
  - plateau : Plateau
  - enPreparation : Kaskrout
  - client : Client
  - numeroClient : int
  + Partie()
  + tick() : void
  + nouveauPain() : void
  + ajouterIngredient(nom : String) : void
  + poserSurPlateau() : void
  + ajouterBoisson(nom : String) : void
  + jeter() : void
  + servir() : void
  + estTerminee() : boolean
  - nouveauClient() : void
  - genererCommande() : Plateau
  - kaskroutAleatoire() : Kaskrout
  - boissonAleatoire() : Boisson
  + getClient() : Client
  + getPlateau() : Plateau
  + getEnPreparation() : Kaskrout
}

class Main <<Console>> {
  - {static} IN : Scanner
  - {static} SECONDES_PAR_ACTION : int = 3
  + {static} main(args : String[]) : void
  - {static} afficher(p : Partie) : void
  - {static} afficherProduit(p : Produit, indent : String) : void
  - {static} numeroter(l : List<String>, debut : int) : String
}

package web {
  class ServeurWeb <<Web>> {
    - {static} PORT_PREFERE : int = 8765
    - {static} DOSSIER_WEB : Path
    - {static} partie : Partie
    - {static} dernierLog : int
    + {static} main(args : String[]) : void
    - {static} demarrerSurPortLibre() : HttpServer
    - {static} action(ex : HttpExchange) : void
    - {static} etatJson() : String
    - {static} produitJson(p : Produit) : String
    - {static} codeDecorateur(k : Kaskrout) : String
    - {static} fichierStatique(ex : HttpExchange) : void
    - {static} repondreJson(ex : HttpExchange, json : String) : void
    - {static} envoyer(ex : HttpExchange, code : int, type : String, corps : byte[]) : void
    - {static} param(ex : HttpExchange, cle : String) : String
  }
}

Caisse --> "1" Caisse : instance
Partie --> "1" Caisse : caisse
Partie --> "1" Plateau : plateau
Partie --> "0..1" Kaskrout : enPreparation
Partie --> "1" Client : client
Client ..> Caisse : encaisse
Main ..> Partie : joue
ServeurWeb --> "0..1" Partie : partie
@enduml
```

## Astuce soutenance
« **Une caisse, des humeurs, des couches, des boîtes** » → Singleton, State, Decorator, Composite.
