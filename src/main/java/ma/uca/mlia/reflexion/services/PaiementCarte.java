package ma.uca.mlia.reflexion.services;

public class PaiementCarte implements Paiement {
    @Override
    public String payer(double montant) {
        return "Carte : " + montant + " EUR debites";
    }

    @Override
    public String nom() {
        return "CARTE";
    }
}