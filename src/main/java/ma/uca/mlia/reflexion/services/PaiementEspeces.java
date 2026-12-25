package ma.uca.mlia.reflexion.services;

public class PaiementEspeces implements Paiement {
    @Override
    public String payer(double montant) {
        return "Especes : " + montant + " EUR encaisses";
    }

    @Override
    public String nom() {
        return "ESPECES";
    }
}