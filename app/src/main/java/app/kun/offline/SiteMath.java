package app.kun.offline;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.*;

public final class SiteMath {
    private SiteMath() {}
    public static final String HELP = "Offline examples (feet, ₹):\narea 35 x 50\ncost 1750 @ 1200\n5% of 210000";
    private static final String N = "([0-9]{1,12}(?:\\.[0-9]{1,4})?)";
    private static final Pattern AREA = Pattern.compile("(?:area|رقبہ|rakba)\\s+"+N+"\\s*[x×*]\\s*"+N);
    private static final Pattern COST = Pattern.compile("(?:cost|لاگت)\\s+"+N+"\\s*@\\s*"+N);
    private static final Pattern SHARE = Pattern.compile(N+"\\s*%\\s*of\\s+"+N);
    private static String show(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
    public static String answer(String raw) {
        String s = raw.trim().toLowerCase(Locale.ROOT).replace('٫','.').replace('٪','%');
        StringBuilder normalized = new StringBuilder();
        for (char c : s.toCharArray()) {
            int d = Character.digit(c,10);
            normalized.append(d < 0 ? c : (char)('0'+d));
        }
        s = normalized.toString();
        if (s.equals("help") || s.equals("مدد")) return HELP;
        for (Pattern pattern : new Pattern[]{AREA,COST,SHARE}) {
            Matcher m = pattern.matcher(s);
            if (!m.matches()) continue;
            BigDecimal a = new BigDecimal(m.group(1)), b = new BigDecimal(m.group(2));
            BigDecimal product = a.multiply(b);
            if (pattern == SHARE) return show(product.movePointLeft(2));
            if (pattern == COST) return show(a)+" ft² × ₹"+show(b)+"/ft² = ₹"+show(product);
            return show(product)+" ft² = "+show(product.multiply(new BigDecimal("0.09290304")))+" m²";
        }
        if (s.matches("(?s)(?:area|رقبہ|rakba|cost|لاگت)\\s+[-+₹.0-9].*") || s.matches("(?s)[-+0-9.].*%.*")) return HELP;
        return null;
    }
}
