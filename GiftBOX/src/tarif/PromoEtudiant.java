package tarif;

public class PromoEtudiant implements PromotionStrategy {
    @Override
    public double calculerRemise(double sousTotal) {
        return sousTotal * 0.10;
    }
}