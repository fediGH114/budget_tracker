package tn.fsb.budget.util;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

/** Petites fonctions d'affichage partagées par les écrans. */
public final class Format {

    private Format() { }

    public static String money(double value) {
        return String.format(Locale.getDefault(), "%.2f TND", value);
    }

    public static String date(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(millis));
    }
}
