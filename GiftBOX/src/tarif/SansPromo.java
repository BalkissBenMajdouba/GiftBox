package tarif;

public class SansPromo implements PromotionStrategy {
    @Override
    public double calculerRemise(double sousTotal) {
        return 0;
    }
}