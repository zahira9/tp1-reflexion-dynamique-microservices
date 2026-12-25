# TP 1 — Programmation dynamique par réflexion dans une architecture microservices

**Cours :** Architecture Microservices — extensibilité et chargement à chaud

**Objectif :** ajouter une implémentation **sans recompiler** le code client, en comparant
trois mécanismes Java : `Class.forName`, **scan d'annotations** et **`ServiceLoader`**
(SPI), puis charger un **plugin externe** (jar) à l'exécution.

> Le lab (31) est protégé par connexion ; ce TP s'appuie sur son titre officiel :
> **« TP 1 : Programmation dynamique par réflexion dans une architecture Microservices »**.

---

## Capture d'exécution

![Plugin chargé à chaud](screenshots/tp1-plugin.png)

`plugin-crypto.jar` contient `PaiementCrypto`, **inconnu du projet principal** (aucun import,
aucune référence), et pourtant chargé à l'exécution.

---

## 1. Le contrat et les stratégies

```java
public interface Paiement {
    String payer(double montant);
    String nom();
}
```

Quatre implémentations : `PaiementCarte`, `PaiementPaypal`, `PaiementEspeces` et
`PaiementCarteCashback` (annotée `@Bonus(pourcentage = 2)`).

Le module **client** (`ChargeurStrategies`) ne connaît que l'**interface**.

## 2. Les quatre mécanismes comparés

| Mécanisme | Code | Quand l'utiliser |
|---|---|---|
| `Class.forName` | `parNom("...PaiementPaypal")` | la classe est **nommée** dans un fichier de configuration |
| **scan de package** | `scanner("target/classes")` | découvrir **toutes** les implémentations présentes |
| **`ServiceLoader`** | `viaServiceLoader()` | mécanisme **standard** (SPI), explicite et contrôlé |
| **annotations** | `avecAnnotation(Bonus.class, ...)` | filtrer par capacité (`@Bonus`, `@Primary`…) |
| **jar externe** | `depuisJar(new File("plugin-crypto.jar"))` | plugin livré **après** la compilation |

## 3. Le plugin externe (le cœur du TP)

`plugin/` contient une implémentation **jamais référencée** par le projet :

```java
public class PaiementCrypto implements Paiement { ... }
```

avec son descripteur SPI :

```
META-INF/services/ma.uca.mlia.reflexion.services.Paiement
  → ma.uca.mlia.reflexion.services.PaiementCrypto
```

```powershell
.\plugin\build-plugin.ps1     # javac + jar + chargement a chaud
```

```
Strategies chargees depuis .../plugin/out/plugin-crypto.jar : 4
  CARTE    -> Carte : 42.0 EUR debites
  PAYPAL   -> PayPal : 42.0 EUR envoyes
  ESPECES  -> Especes : 42.0 EUR encaisses
  CRYPTO   -> Crypto : 42.0 EUR          <- ajoutee sans recompiler le client
```

Côté code :

```java
URLClassLoader chargeur = new URLClassLoader(new URL[]{jar.toURI().toURL()},
                                             Paiement.class.getClassLoader());
ServiceLoader.load(Paiement.class, chargeur)
```

## 4. Vérifications

```
Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Test | Vérifie |
|---|---|
| chargement par nom | instanciation + appel de la méthode |
| classe hors contrat | rejet explicite (`n'implemente pas Paiement`) |
| classe inexistante | erreur claire, pas de `NullPointerException` |
| scan | découvre **4** stratégies |
| `ServiceLoader` | retourne **3** classes (celles déclarées dans le SPI) |
| annotation | une seule classe `@Bonus`, avec `pourcentage = 2` |

## 5. Pièges

| Piège | Symptôme | Correctif |
|---|---|---|
| `ServiceLoader` et classes non déclarées | elles sont **silencieusement ignorées** | mettre à jour `META-INF/services` (le scan les trouve, pas le SPI) |
| classe sans constructeur public sans argument | `NoSuchMethodException` | constructeur par défaut explicite |
| classe interne (`$`) dans un scan | double instanciation / erreurs | filtrer `$` dans le nom de fichier |
| `Class.forName` sur une classe absente | `ClassNotFoundException` | message d'erreur explicite plutôt que stacktrace brute |
| `URLClassLoader` non fermé | fuite de descripteurs de fichiers | `try-with-resources` en production |

## 6. Pourquoi c'est un sujet de microservices

* **Extensibilité sans redéploiement du cœur** : un nouveau connecteur (paiement, export,
  notification) arrive sous forme de jar ;
* **inversion de dépendance** : le serveur ne dépend que de l'interface, les
  implémentations dépendent du serveur ;
* **risque** : charger du code arbitraire à chaud est une **surface d'attaque** ; en
  production, on signe les plugins et on les isole (ClassLoader dédié, permissions).

C'est le même principe qui sous-tend les plugins Jenkins et les extensions Spring Boot.