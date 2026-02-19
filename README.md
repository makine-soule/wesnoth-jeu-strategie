# Wesnoth VR2a – Jeu de Stratégie Tour par Tour

Projet de programmation - L2 Informatique  
Université Paris Cité – Année universitaire 2024–2025  
Réalisé par :  
- SOULE Makine  
- NGUYEN Minh Dat  
- ABDULRAHMAN Mohamad  
- BONNEFOY Armand  
- SELLAHI Reda  

## Résumé

Ce projet consiste en la réealisation d’une variante originale du jeu de strat´egie au
tour par tour **The Battle for Wesnoth** , combinant stratégie tour par tour, gestion de ressources, et personnalisation des unités via un arbre de talents. Il intègre un moteur de jeu MVC complet, une interface intuitive et un système multijoueur LAN partiellement implémenté. Le gameplay repose sur la capture de villages, la production d’unités, les classes/races spécialisées, et une génération procédurale de cartes.

---

## Fonctionnalités Clés

- Système de tours alternés (mouvements, attaques, productions)
- Combats tactiques (poison, repoussement, explosion, etc.)
- Races et classes combinables : chaque unité hérite d’une mobilité et d’une capacité offensive spécifiques
- Arbre de talents raciaux personnalisable par joueur
- Capture et contrôle de villages avec zones d’influence
- Génération procédurale de cartes (avec choix de biome, joueurs)
- Système économique basé sur les gemmes et le contrôle de territoire
- Multijoueur LAN (serveur/client, stable mais pas encore intégré à la branche principale)
- Interface graphique intuitive avec actions contextuelles et retour visuel

---

## Technologies et Architecture

- **Langage** : Java 17+
- **Interface** : Java Swing
- **Structure MVC** : `model/`, `view/`, `controller/`
- **JSON** : pour charger des cartes statiques
- **Réseau** : sockets Java pour le multijoueur
- **Organisation agile** : développement par sprints avec revues hebdomadaires

---

## Structure du projet

```
├───controller
├───lib
├───main
├───model
│   ├───dao
│   ├───entities
│   │   └───unites
│   │       ├───classes
│   │       └───races
│   ├───services
│   ├───sound
│   └───talent
├───ressources
│   ├───data
│   │   ├───fonts
│   │   └───images
│   │       ├───bg
│   │       ├───sols
│   │       ├───sprites
│   │       │   ├───Elfe
│   │       │   ├───Homme
│   │       │   ├───Kragmors
│   │       │   ├───Nain
│   │       │   ├───Orcs
│   │       │   ├───Shorguls
│   │       │   └───Villages
│   │       └───ui
│   └───sons
│       ├───Degats
│       ├───effets
│       ├───musics
│       └───voix
├───test
└───view
```

---

## Compilation et Lancement

Assurez-vous d’être dans le répertoire racine du projet, puis exécutez :

```bash
javac main/Launcher.java
java main.Launcher
```

> Utilisez un IDE comme IntelliJ ou VSCode pour plus de confort.

---

## Contributeurs

- SOULE Makine  
- NGUYEN Minh Dat  
- ABDULRAHMAN Mohamad  
- BONNEFOY Armand  
- SELLAHI Reda  

---

## Licence

Ce projet est réalisé dans un cadre académique et n'est pas sous licence ouverte.
