package util;

public class Validator {
    private Validator() { }

    public static boolean estVide(String texte) {
        return texte == null || texte.trim().isEmpty();
    }

    // 8 à 15 chiffres, avec + et espaces autorisés
    public static boolean telephoneValide(String tel) {
        return tel != null && tel.replace(" ", "").matches("\\+?\\d{8,15}");
    }
}
