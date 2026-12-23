package kargo.ui;

public enum GorevliTuru {
    SUBE_GOREVLISI("Şube görevlisi"),
    DAGITIM_GOREVLISI("Dağıtım görevlisi");

    private final String gorunenAd;

    GorevliTuru(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
