package ru.study.kurs;
import java.math.*;
import java.util.*;

final class Rates {
    final String date;
    final Map<String,BigDecimal> rub = new TreeMap<>();
    Rates(String date) {
        this.date = date;
        rub.put("RUB", BigDecimal.ONE);
    }
    void add(String code, String value, String units) {
        BigDecimal v = new BigDecimal(value.replace(',', '.'));
        BigDecimal n = new BigDecimal(units);
        if (!code.matches("[A-Z]{3}") || v.signum()<=0 || n.signum()<=0 || rub.containsKey(code))
            throw new IllegalArgumentException();
        rub.put(code, v.divide(n, MathContext.DECIMAL128));
    }
    String convert(String input, String from, String to) {
        String s = input.trim().replace(',', '.');
        if (!s.matches("[0-9]{1,12}([.][0-9]{1,4})?")) throw new IllegalArgumentException();
        return new BigDecimal(s).multiply(rub.get(from))
                .divide(rub.get(to), 2, RoundingMode.HALF_UP).toPlainString().replace('.', ',');
    }
}
