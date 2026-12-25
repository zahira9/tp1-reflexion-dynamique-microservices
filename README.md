# TP 1 — Programmation dynamique par réflexion

Ajouter une implémentation **sans recompiler** : `Class.forName`, scan d'annotations,
`ServiceLoader` (SPI) et chargement d'un **plugin jar à chaud**.

📄 **Rapport : [docs/RAPPORT-TP01.md](docs/RAPPORT-TP01.md)**

## Aperçu

![Plugin à chaud](docs/screenshots/tp1-plugin.png)

## Lancer

```powershell
mvn clean verify                        # 6 tests
.\plugin\build-plugin.ps1               # compile le plugin, le charge à chaud
```

## Structure

| Élément | Rôle |
|---|---|
| `services/Paiement.java` | contrat commun |
| `services/Paiement*` | 4 implémentations (dont `@Bonus`) |
| `ChargeurStrategies.java` | 4 modes de chargement dynamique |
| `plugin/` | plugin externe (`PaiementCrypto`) + script de build |
| `META-INF/services/...` | descripteur SPI |

## Points clés

- `Class.forName` → instanciation par **nom** issu d'une configuration
- scan de package → découverte **sans liste**
- `ServiceLoader` → standard, mais **seules** les classes déclarées dans `META-INF/services`
- `URLClassLoader` + SPI → **plugin jar** ajouté après compilation
- annotations → filtrage par capacité (`@Bonus(pourcentage = 2)`)

## Validation

```
Tests run: 6, Failures: 0, Errors: 0  →  BUILD SUCCESS
Plugin CRYPTO chargé depuis un jar externe (4 stratégies au total)
```