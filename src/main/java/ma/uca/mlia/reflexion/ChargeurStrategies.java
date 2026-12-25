package ma.uca.mlia.reflexion;

import java.io.File;
import java.lang.annotation.Annotation;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

import ma.uca.mlia.reflexion.services.Paiement;

/**
 * TP 1 - Programmation dynamique par reflexion.
 *
 * Compare trois facons de decouvrir et d'instancier des implementations :
 *  1. liste explicite + Class.forName (reflexion par nom)
 *  2. scan d'un repertoire + Class.forName + isAssignableFrom (decouverte)
 *  3. ServiceLoader (SPI, le mecanisme standard de la plateforme)
 *
 * Aucune de ces approches ne reference les classes concretes a la compilation
 * du cote "client" : c'est ce qui permet d'ajouter une strategie sans recompiler.
 */
public final class ChargeurStrategies {

    private static final String PACKAGE = "ma.uca.mlia.reflexion.services";

    private ChargeurStrategies() {
    }

    /** 1. Par nom complet : la liste reste une donnee (configuration, fichier...). */
    public static Paiement parNom(String nomClasse) {
        try {
            Class<?> c = Class.forName(nomClasse);
            if (!Paiement.class.isAssignableFrom(c)) {
                throw new IllegalArgumentException(nomClasse + " n'implemente pas Paiement");
            }
            return (Paiement) c.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Classe introuvable ou non instanciable : " + nomClasse, e);
        }
    }

    /** 2. En decouvrant toutes les implementations dans un repertoire de classes. */
    public static List<Paiement> scanner(String repertoireClasses) {
        List<Paiement> trouvees = new ArrayList<>();
        File dossier = new File(repertoireClasses, PACKAGE.replace('.', File.separatorChar));
        if (!dossier.isDirectory()) {
            return trouvees;
        }
        File[] fichiers = dossier.listFiles((d, n) -> n.endsWith(".class") && !n.contains("$"));
        if (fichiers == null) {
            return trouvees;
        }
        for (File f : fichiers) {
            String nom = f.getName().replace(".class", "");
            try {
                Class<?> c = Class.forName(PACKAGE + "." + nom);
                if (Paiement.class.isAssignableFrom(c) && !c.isInterface()) {
                    trouvees.add((Paiement) c.getDeclaredConstructor().newInstance());
                }
            } catch (ReflectiveOperationException e) {
                // une classe non instanciable ne doit pas arreter le scan
            }
        }
        return trouvees;
    }

    /** 3. ServiceLoader : lit le fichier META-INF/services (SPI). */
    public static List<Paiement> viaServiceLoader() {
        List<Paiement> liste = new ArrayList<>();
        for (Paiement p : ServiceLoader.load(Paiement.class)) {
            liste.add(p);
        }
        return liste;
    }

    /** 4. Injection par annotation (exemple d'inspection des annotations). */
    public static List<Paiement> avecAnnotation(Class<? extends Annotation> annotation, String baseDir) {
        return scanner(baseDir).stream()
                .filter(p -> p.getClass().isAnnotationPresent(annotation))
                .toList();
    }

    /** Charge un jar externe a chaud (URLClassLoader) : plugin au sens strict. */
    public static List<Paiement> depuisJar(File jar) {
        try {
            URLClassLoader chargeur = new URLClassLoader(new URL[]{jar.toURI().toURL()}, Paiement.class.getClassLoader());
            List<Paiement> liste = new ArrayList<>();
            for (Paiement p : ServiceLoader.load(Paiement.class, chargeur)) {
                liste.add(p);
            }
            return liste;
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de charger " + jar, e);
        }
    }
}