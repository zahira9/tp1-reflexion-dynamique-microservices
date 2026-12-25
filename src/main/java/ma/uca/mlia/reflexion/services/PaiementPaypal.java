package ma.uca.mlia.reflexion.services;

public class PaiementPaypal implements Paiement {
    @Override
    public String payer(double montant) {
        return "PayPal : " + montant + " EUR envoyes";
    }

    @Override
    public String nom() {
        return "PAYPAL";
    }
}