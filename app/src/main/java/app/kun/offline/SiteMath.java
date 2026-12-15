package app.kun.offline;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.regex.*;

public final class SiteMath {
    private SiteMath() {}
    public static final String HELP = "Offline examples (feet, ₹):\narea 35 x 50\ncost 1750 @ 1200\n5% of 210000\nestimate 35 x 50 @ 1200 + 5%\ncost last @ 1200 (after area)\n5% of last (after cost)";
    private static final String N = "([0-9]{1,12}(?:\\.[0-9]{1,4})?)";
    private static final Pattern AREA = Pattern.compile("(?:area|رقبہ|rakba)\\s+"+N+"\\s*[x×*]\\s*"+N);
    private static final Pattern COST = Pattern.compile("(?:cost|لاگت)\\s+"+N+"\\s*@\\s*"+N);
    private static final Pattern SHARE = Pattern.compile(N+"\\s*%\\s*of\\s+"+N);
    private static final Pattern ESTIMATE = Pattern.compile("(?:estimate|تخمینہ)\\s+"+N+"\\s*[x×*]\\s*"+N+"\\s*@\\s*"+N+"(?:\\s*\\+\\s*"+N+"\\s*%)?");
    private static final Pattern LAST_COST = Pattern.compile("(?:cost|لاگت)\\s+last\\s*@\\s*"+N);
    private static final Pattern LAST_SHARE = Pattern.compile(N+"\\s*%\\s*of\\s+last");

    public static final class Result {
        public final String text, unit, value;
        public Result(String text, String unit, String value) {
            this.text=text; this.unit=unit; this.value=value;
        }
    }
    private static Result message(String text) { return new Result(text,"",""); }
    private static Result amount(String text, BigDecimal n) { return new Result(text,"INR",show(n)); }
    private static String show(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
    public static String answer(String raw) {
        Result result = calculate(raw,null);
        return result == null ? null : result.text;
    }
    public static Result calculate(String raw, Result last) {
        String s = raw.trim().toLowerCase(Locale.ROOT).replace('٫','.').replace('٪','%');
        StringBuilder normalized = new StringBuilder();
        for (char c : s.toCharArray()) {
            int d = Character.digit(c,10);
            normalized.append(d < 0 ? c : (char)('0'+d));
        }
        s = normalized.toString().replaceAll("[ً-ْـ؜]","").replaceFirst("^احسب\\s+","")
            .replaceFirst("^(?:ال)?مساحة\\s+","area ").replaceFirst("^(?:ال)?تكلفة\\s+","cost ")
            .replaceFirst("^تقدير\\s+","estimate ").replace("السابق","last")
            .replaceAll("%\\s*من\\s*","% of ").replace(" بسعر "," @ ").replace(" في "," x ");
        if (s.equals("help") || s.equals("مدد")) return message(HELP);
        Matcher estimate = ESTIMATE.matcher(s);
        if (estimate.matches()) {
            BigDecimal length=new BigDecimal(estimate.group(1)), width=new BigDecimal(estimate.group(2));
            BigDecimal area=length.multiply(width), rate=new BigDecimal(estimate.group(3));
            BigDecimal percent=new BigDecimal(estimate.group(4)==null?"0":estimate.group(4));
            if (area.signum()==0 || rate.signum()==0) return message("Dimensions and rate must be positive.");
            BigDecimal base=area.multiply(rate), extra=base.multiply(percent).movePointLeft(2);
            BigDecimal total=base.add(extra);
            return amount("Area: "+show(area)+" ft²\\nBase at ₹"+show(rate)+"/ft²: ₹"+show(base)
                +"\\nExtra ("+show(percent)+"%): ₹"+show(extra)+"\\nTotal: ₹"+show(total)
                +"\\nUses only the rate and extra you entered.",total);
        }
        Matcher cost=LAST_COST.matcher(s), share=LAST_SHARE.matcher(s);
        if (cost.matches() || share.matches()) {
            boolean useArea=cost.matches();
            String required=useArea?"ft²":"INR";
            if (last==null || !required.equals(last.unit) || last.value==null ||
                    !last.value.matches("[0-9]{1,48}(?:\\.[0-9]{1,24})?"))
                return message(useArea?"Calculate an area first, e.g. area 35 x 50":"Calculate a cost or estimate first.");
            BigDecimal start=new BigDecimal(last.value);
            BigDecimal factor=new BigDecimal((useArea?cost:share).group(1));
            BigDecimal result=start.multiply(factor);
            if (useArea) return amount(show(start)+" ft² × ₹"+show(factor)+"/ft² = ₹"+show(result),result);
            result=result.movePointLeft(2);
            return amount(show(factor)+"% of ₹"+show(start)+" = ₹"+show(result),result);
        }
        if (s.matches("(?s)(?:estimate|تخمینہ|cost last|لاگت last)(?:\\s.*)?")) return message(HELP);
        for (Pattern pattern : new Pattern[]{AREA,COST,SHARE}) {
            Matcher m = pattern.matcher(s);
            if (!m.matches()) continue;
            BigDecimal a = new BigDecimal(m.group(1)), b = new BigDecimal(m.group(2));
            BigDecimal product = a.multiply(b);
            if (pattern == SHARE) return message(show(product.movePointLeft(2)));
            if (pattern == COST) return amount(show(a)+" ft² × ₹"+show(b)+"/ft² = ₹"+show(product),product);
            return new Result(show(product)+" ft² = "+show(product.multiply(new BigDecimal("0.09290304")))+" m²","ft²",show(product));
        }
        if (s.matches("(?s)(?:area|رقبہ|rakba|cost|لاگت)\\s+[-+₹.0-9].*") || s.matches("(?s)[-+0-9.].*%.*")) return message(HELP);
        return null;
    }
}

