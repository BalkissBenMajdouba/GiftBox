package tarif;

public class PromoBlackFriday implements PromotionStrategy {
    @Override
    public double calculerRemise(double sousTotal) {
        return sousTotal * 0.25;
    }
}