package ru.sfedu.catalog.util;

import ru.sfedu.catalog.model.Author;
import java.time.Year;
import java.util.Locale;

public final class Validator {
    private Validator() {}

    public static boolean year(String value) {
        return value != null && value.matches("[1-9][0-9]{3}")
                && Integer.parseInt(value) <= Year.now().getValue();
    }

    public static String isbn(String value) {
        return value.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    public static boolean validIsbn(String value) {
        if (value == null) return false;
        String code = isbn(value);
        int sum = 0;
        if (code.matches("[0-9]{9}[0-9X]")) {
            for (int i = 0; i < 10; i++) {
                int digit = code.charAt(i) == 'X' ? 10 : code.charAt(i) - '0';
                sum += digit * (10 - i);
            }
            return sum % 11 == 0;
        }
        if (!code.matches("97[89][0-9]{10}")) return false;
        for (int i = 0; i < 13; i++) {
            sum += (code.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }

    public static String book(String title, String code, String year, Author author) {
        if (title == null || title.isBlank()) return "Укажите название книги.";
        if (!validIsbn(code)) return "Проверьте ISBN-10 или ISBN-13 и контрольную цифру.";
        if (!year(year)) return yearHint();
        if (author == null) return "Выберите автора.";
        if (Integer.parseInt(year) < author.birthYear())
            return "Год издания раньше рождения автора.";
        return "";
    }

    public static String author(String first, String last, String year) {
        if (first == null || first.isBlank() || last == null || last.isBlank())
            return "Заполните имя и фамилию.";
        if (!year(year)) return yearHint();
        return "";
    }

    private static String yearHint() {
        return "Введите год от 1000 до " + Year.now().getValue() + ".";
    }
}
