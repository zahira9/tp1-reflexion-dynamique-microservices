package ma.uca.mlia.reflexion.services;

/** Contrat commun des strategies de paiement (branché par réflexion). */
public interface Paiement {
    String payer(double montant);
    String nom();
}