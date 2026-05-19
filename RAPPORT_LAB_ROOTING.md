# Rapport de Lab : Rooting et Sécurité Android

## 1. Fiche Périmètre

| Champ | Valeur |
|---|---|
| App | TestApp v1.0 (com.example.testapp) |
| Support | AVD Pixel 6 (Android 14 - API 34) |
| Objectif | Comprendre rooting et impacts sur la sécurité Android |
| Données | Fictives (aucune donnée réelle utilisée) |
| Réseau | Test (environnement isolé) |

---

## 2. Android Security - Résumé (6 lignes)

- **Sandboxing des applications** : chaque application est isolée des autres dans son propre processus avec son propre utilisateur Linux
- **Modèle de permissions** : contrôle d'accès aux ressources sensibles (caméra, localisation, contacts) via un système de permissions demandées à l'installation ou à l'exécution
- **Isolation et intégrité globale** : le système protège les partitions système en lecture seule et vérifie l'intégrité au démarrage
- **Chiffrement** : les données utilisateur sont chiffrées au repos via File-Based Encryption (FBE)
- **Verified Boot** : garantit que le logiciel démarré est authentique et non modifié
- **SELinux** : applique des politiques de contrôle d'accès obligatoire (MAC) sur tous les processus

---

## 3. Verified Boot

**Objectif principal** : Garantir que le système qui démarre est celui prévu par le fabricant, sans modifications malveillantes.

**Chaîne de confiance (chain of trust)** : Série de vérifications où chaque composant vérifie l'authenticité du suivant avant de lui faire confiance. ROM Boot → Bootloader → VBoot → Kernel → System — chaque maillon vérifie la signature du suivant.

**Pourquoi l'intégrité au démarrage est critique** : Si le démarrage est compromis, toutes les protections ultérieures (sandboxing, permissions, chiffrement) peuvent être contournées, car l'attaquant contrôle le socle de confiance.

**Vérification AVD** :
```
ro.boot.verifiedbootstate = orange  ← Système non signé (normal pour émulateur)
```

---

## 4. AVB (Android Verified Boot)

AVB (Android Verified Boot) est l'évolution de Verified Boot qui ajoute :
- **Vérification d'intégrité moderne** : utilise dm-verity (device-mapper verity) pour vérifier les blocs des partitions système au moment de l'accès
- **Protection anti-rollback** : empêche l'installation de versions antérieures du système qui pourraient contenir des failles connues, via un compteur de version (rollback index) stocké dans une zone matérielle sécurisée

---

## 5. Définition du Rooting (4 phrases)

1. **Root** = obtention des privilèges super-utilisateur (uid=0) sur un appareil Android, donnant un contrôle complet du système.
2. Cela modifie les protections et la confiance du système : verifiedbootstate passe à "orange", verity peut être contourné via overlayfs.
3. Utile en laboratoire pour observer les comportements d'applications face à un attaquant privilégié et tester la robustesse du stockage.
4. Risqué, donc nécessite isolement (AVD dédié), traçabilité (logs, captures) et reset complet en fin de séance.

---

## 6. Intérêt en Laboratoire

En labo, un environnement privilégié peut aider à :
1. **Observer des artefacts système** normalement inaccessibles (fichiers dans /data/data/)
2. **Analyser les comportements runtime** de l'application à bas niveau (processus, sockets, logs)
3. **Tester la robustesse du stockage** face à un attaquant privilégié (vérifier si les données sensibles sont chiffrées ou en clair)

> Labo autorisé uniquement. Ne jamais effectuer ces tests sur un appareil personnel.

---

## 7. Matrice de Risques (8 risques)

| # | Risque | Description |
|---|---|---|
| 1 | Intégrité non garantie | Conclusions biaisées sur la sécurité réelle car le système est modifié |
| 2 | Surface d'attaque accrue | Si l'appareil sort du labo, exposition à des menaces externes |
| 3 | Données sensibles exposées | Violation potentielle de confidentialité si données présentes |
| 4 | Instabilité système | Tests non reproductibles et résultats incohérents |
| 5 | Mélange comptes perso/test | Fuite possible d'informations personnelles |
| 6 | Mauvais nettoyage fin de séance | Persistance de données sensibles sur l'AVD |
| 7 | Réseau non isolé | Effets involontaires sur systèmes externes |
| 8 | Traçabilité insuffisante | Impossible de reproduire ou d'auditer les tests |

---

## 8. Mesures Défensives (8 mesures)

| # | Mesure | Description |
|---|---|---|
| 1 | Réseau isolé | Éviter toute communication non contrôlée |
| 2 | Données fictives uniquement | Éliminer tout risque de fuite réelle |
| 3 | AVD dédié | Exclusivement réservé aux tests de sécurité |
| 4 | Wipe en fin de séance | Ne laisser aucune trace après les tests |
| 5 | Journal de configuration détaillé | Assurer la reproductibilité des tests |
| 6 | Aucun compte personnel | Éviter tout mélange de données |
| 7 | Contrôle strict des APK | Limiter les risques d'introduction de code malveillant |
| 8 | Horodatage + captures | Traçabilité complète des étapes |

---

## 9. OWASP MASVS - 2 Exigences

1. **MASVS-STORAGE-1** : Les données sensibles (API keys, mots de passe, tokens) doivent être stockées de manière sécurisée via des fonctions de chiffrement appropriées (Android Keystore, EncryptedSharedPreferences).
2. **MASVS-NETWORK-1** : Les communications réseau doivent utiliser TLS avec une configuration correcte (vérification des certificats, pas de trust all hostnames) pour protéger les données en transit.

---

## 10. OWASP MASTG - 2 Idées de Tests

1. **Vérifier le stockage** (MASTG-TEST-0031) : Examiner les fichiers SharedPreferences dans `/data/data/com.example.testapp/shared_prefs/` pour détecter des informations sensibles stockées en clair.
2. **Analyser les logs** (MASTG-TEST-0029) : Utiliser `adb logcat` avec des filtres pour détecter des fuites d'informations sensibles dans les logs système pendant l'exécution de l'application.

---

## 11. Résultats des Commandes de Rooting

```
=== ÉTAT INITIAL ===

adb devices
List of devices attached
emulator-5554   device

adb root
restarting adbd as root

adb remount
Successfully disabled verity
Using overlayfs for /system, /vendor, /product, /system_dlkm, /system_ext
Verity disabled; overlayfs enabled.
Now reboot your device for settings to take effect

=== VÉRIFICATIONS ===

adb shell id
uid=0(root) gid=0(root)

adb shell getprop ro.boot.verifiedbootstate
orange

adb shell getprop ro.boot.veritymode
enforcing  (overlayfs actif malgré tout)

adb shell getprop ro.boot.vbmeta.device_state
[non défini - image AVD par défaut]
```

---

## 12. Fiche Environnement

| Champ | Valeur |
|---|---|
| Date | 19/05/2026 |
| Auteur | [Nom] |
| Support | AVD Pixel 6 - Android 14 (API 34) |
| Version Android | 14 (android-34) |
| App testée | TestApp v1.0 (com.example.testapp) |
| État AVD départ | Neuf (wipe data effectué) |
| Image système | default/x86_64 |

### 3 Scénarios de Test

1. **Écran d'accueil (Login)** : Lancer l'app, saisir identifiant/mot de passe fictifs, cliquer sur Login
2. **Recherche d'item** : Depuis l'écran principal, cliquer sur "Rechercher" pour rafraîchir la liste des produits
3. **Détail produit** : Cliquer sur un item de la liste pour voir sa fiche détaillée

### Observations Factuelles
- `adb root` réussi → uid=0(root)
- `adb remount` réussi → overlayfs monté, verity contourné
- `verifiedbootstate = orange` → intégrité non garantie
- Application installée et fonctionnelle sur AVD rooté
- L'application stocke les credentials en clair dans SharedPreferences (faille de sécurité délibérée)

### Limites
- AVD émulé (pas un device physique)
- Image système non signée (orange par défaut sur AVD)
- Pas de test de détection de root par l'application

### Reset effectué : [À compléter]
- Wipe AVD : Oui / Non
- Preuve : screenshot assistant initial [à joindre]

---

## 13. Checklist Finale

### Début de séance
- [x] Périmètre écrit
- [x] AVD neuf (Pixel 6, wipe data)
- [x] App test installée (TestApp v1.0)
- [x] 3 scénarios notés
- [x] Versions Android (14) / App (1.0) notées

### Fin de séance
- [ ] Données de test supprimées
- [ ] Reset effectué (wipe AVD)
- [ ] Preuve du reset (capture d'écran)
- [ ] Rapport + traçabilité sauvegardés
- [ ] Aucun compte personnel utilisé

---

## 14. Captures d'Écrans Incluses

Les fichiers suivants sont joints au rapport :
- `screenshot_app_login.png` - Écran de connexion de l'app
- `screenshot_app_main.png` - Écran principal avec liste d'items
- `screenshot_app_detail.png` - Écran détail d'un produit
- `logcat_root_check.txt` - Logcat contenant les preuves de l'état rooté
- `rooting_commands_output.txt` - Sortie complète des commandes de rooting

---

## Annexe : Schéma de la Chaîne de Confiance

```
ROM (boot ROM)
  ↓ vérifie signature
Bootloader (ABL)
  ↓ vérifie signature  
VBoot (verified boot)
  ↓ vérifie signature AVB
Kernel + initramfs
  ↓ vérifie dm-verity
System Partition
  ↓
Android OS
```

**Impact du root sur la chaîne** :
Système normal : ROM → Bootloader → VBoot → Kernel → System (protégé)
Système rooté  : ROM → Bootloader → VBoot → Kernel → System (modifiable via root)

---
