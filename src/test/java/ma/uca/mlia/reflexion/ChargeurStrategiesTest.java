package ma.uca.mlia.reflexion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ma.uca.mlia.reflexion.services.Bonus;
import ma.uca.mlia.reflexion.services.Paiement;

/**
 * TP 1 - verifications sur le chargement dynamique.
 */
class ChargeurStrategiesTest {

    private static final String CLASSES = "target/classes";

    @Test
    void chargementParNom() {
        Paiement p = ChargeurStrategies.parNom("ma.uca.mlia.reflexion.services.PaiementPaypal");
        assertEquals("PAYPAL", p.nom());
        assertTrue(p.payer(10).contains("10.0"));
    }

    @Test
    void classeQuiNImplementePasLeContratRejetee() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> ChargeurStrategies.parNom("java.lang.String"));
        assertTrue(e.getMessage().contains("n'implemente pas"));
    }

    @Test
    void classeInexistanteDonneUneErreurClaire() {
        assertThrows(IllegalArgumentException.class,
                () -> ChargeurStrategies.parNom("ma.uca.mlia.reflexion.services.Inconnue"));
    }

    @Test
    void scanDecouvreToutesLesStrategies() {
        List<Paiement> liste = ChargeurStrategies.scanner(CLASSES);
        List<String> noms = liste.stream().map(Paiement::nom).sorted().toList();
        assertTrue(noms.containsAll(List.of("CARTE", "PAYPAL", "ESPECES", "CARTE_CASHBACK")), "trouvees : " + noms);
        assertEquals(4, liste.size());
    }

    @Test
    void serviceLoaderNeRetourneQueLesClassesDeclarees() {
        List<Paiement> liste = ChargeurStrategies.viaServiceLoader();
        // le SPI declare 3 classes ; CARTE_CASHBACK n'y figure pas
        assertEquals(3, liste.size());
        assertTrue(liste.stream().noneMatch(p -> p.nom().equals("CARTE_CASHBACK")));
    }

    @Test
    void inspectionDesAnnotations() {
        List<Paiement> bonus = ChargeurStrategies.avecAnnotation(Bonus.class, CLASSES);
        assertEquals(1, bonus.size());
        assertEquals("CARTE_CASHBACK", bonus.get(0).nom());
        assertEquals(2, bonus.get(0).getClass().getAnnotation(Bonus.class).pourcentage());
    }
}