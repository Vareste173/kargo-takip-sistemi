package kargo.kargo;

public class TeslimEdilmisKargoException extends RuntimeException {
    private final String takipNo;

    public TeslimEdilmisKargoException(String takipNo) {
        super("Teslim edilmiş kargo güncellenemez: " + takipNo);
        this.takipNo = takipNo;
    }

    public String getTakipNo() {
        return takipNo;
    }
}