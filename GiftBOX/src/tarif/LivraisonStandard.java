package tarif;

public class LivraisonStandard implements LivraisonStrategy {
    @Override
    public double calculerFrais() {
        return 7.0;
    }
}