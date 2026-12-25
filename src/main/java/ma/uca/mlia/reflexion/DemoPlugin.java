package ma.uca.mlia.reflexion;

import java.io.File;

/**
 * Demonstration : charge un plugin externe (jar) jamais reference a la compilation.
 *   java -cp target/classes DemoPlugin target/plugin-crypto.jar
 */
public final class DemoPlugin {
    public static void main(String[] args) {
        var liste = ChargeurStrategies.depuisJar(new File(args[0]));
        System.out.println("Strategies chargees depuis " + args[0] + " : " + liste.size());
        liste.forEach(p -> System.out.println("  " + p.nom() + " -> " + p.payer(42)));
    }
}