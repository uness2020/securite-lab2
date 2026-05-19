# Lab 2 - Rooting et Sécurité Android

## Objectif
Comprendre le rooting Android, son impact sur les mécanismes de sécurité (Verified Boot, AVB, verity), et les implications pour la sécurité des applications mobiles.

## Environnement de test
- **AVD** : Pixel 6 - Android 14 (API 34)
- **Image** : default/x86_64
- **App testée** : TestApp v1.0 (com.example.testapp)
- **Réseau** : Isolé (données fictives uniquement)

## Résultats clés

### Rooting
| Commande | Résultat |
|---|---|
| `adb root` | OK - adbd running as root |
| `adb shell id` | `uid=0(root)` ✅ |
| `adb remount` | overlayfs enabled (verity contourné) |

### État du système
| Propriété | Valeur | Interprétation |
|---|---|---|
| `ro.boot.verifiedbootstate` | `orange` | Intégrité non garantie |
| `ro.boot.veritymode` | `enforcing` | dm-verity actif (contourné par overlayfs) |

## Fichiers du rapport
- `RAPPORT_LAB_ROOTING.md` — Rapport complet (20 étapes)
- `screenshot_app_login.png` — Écran connexion TestApp
- `screenshot_app_main.png` — Écran principal avec liste
- `screenshot_app_detail.png` — Détail d'un produit
- `logcat_root_check.txt` — Logs système (preuve état rooté)
- `rooting_commands_output.txt` — Sortie des commandes ADB

## Contenu du rapport
1. Fiche périmètre
2. Résumé sécurité Android (sandboxing, permissions, isolation)
3. Verified Boot - chaîne de confiance
4. AVB - protection anti-rollback
5. Définition du rooting (4 phrases)
6. Intérêt en laboratoire
7. Matrice de risques (8 risques)
8. Mesures défensives (8 mesures)
9. OWASP MASVS - 2 exigences
10. OWASP MASTG - 2 tests
11. Résultats des commandes
12. Fiche environnement
13. Checklist début/fin de séance
14. Captures d'écran
