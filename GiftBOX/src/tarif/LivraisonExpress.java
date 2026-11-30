package tarif;

public class LivraisonExpress implements LivraisonStrategy {
    @Override
    public double calculerFrais() {
        return 12.0;
    }
}