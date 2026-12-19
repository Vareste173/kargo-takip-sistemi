package kargo.takip;

import kargo.kargo.KargoBulunamadiException;

public interface KargoSorgulanabilir {
    TakipGorunumu takipBilgisiGetir(String takipNo) throws KargoBulunamadiException;
}