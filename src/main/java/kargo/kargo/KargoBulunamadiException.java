package kargo.kargo;

public class KargoBulunamadiException extends RuntimeException {
    private final String takipNo;

    public KargoBulunamadiException(String takipNo) {
        super("Kargo bulunamadı: " + takipNo);
        this.takipNo = takipNo;
    }

    public String getTakipNo() {
        return takipNo;
    }
}