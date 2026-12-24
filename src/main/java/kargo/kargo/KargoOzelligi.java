package kargo.kargo;

public enum KargoOzelligi {
    KIRILABILIR("Kırılabilir"),
    AGIR("Ağır"),
    SIVI("Sıvı"),
    DEGERLI("Değerli"),
    DIKKATLI_TASIMA("Dikkatli taşıma");

    private final String gorunenAd;

    KargoOzelligi(String gorunenAd) {
        this.gorunenAd = gorunenAd;
    }

    @Override
    public String toString() {
        return gorunenAd;
    }
}
