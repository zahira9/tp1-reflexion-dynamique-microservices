package ma.uca.mlia.reflexion.services;

@Bonus(pourcentage = 2)
public class PaiementCarteCashback implements Paiement {
    @Override
    public String payer(double montant) {
        return "Carte cashback : " + montant + " EUR (-2%)";
    }

    @Override
    public String nom() {
        return "CARTE_CASHBACK";
    }
}