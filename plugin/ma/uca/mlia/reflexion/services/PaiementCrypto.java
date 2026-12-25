package ma.uca.mlia.reflexion.services;

/** Plugin externe : compile a part, JAMAIS reference par le projet principal. */
public class PaiementCrypto implements Paiement {
    @Override public String payer(double montant) { return "Crypto : " + montant + " EUR"; }
    @Override public String nom() { return "CRYPTO"; }
}