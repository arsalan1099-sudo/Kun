import app.kun.offline.SiteMath;
public class SiteMathTest {
    static void check(String q,String expected) {
        String actual=SiteMath.answer(q);
        if (!java.util.Objects.equals(actual,expected)) throw new AssertionError(q+" -> "+actual);
    }
    public static void main(String[] args) {
        check("Area 35 x 50","1750 ft² = 162.58032 m²");
        check("رقبہ ۳۵×۵۰","1750 ft² = 162.58032 m²");
        check("cost 1750 @ 1200","1750 ft² × ₹1200/ft² = ₹2100000");
        check("لاگت ۱۰ @ ۰٫۵","10 ft² × ₹0.5/ft² = ₹5");
        check("५% of २१००००","10500");
        check("0.1% of 0.1","0.0001");
        check("area -2x3",SiteMath.HELP);
        check("area 35x50 meters",SiteMath.HELP);
        check("cost 10 @ 1,000",SiteMath.HELP);
        check("help",SiteMath.HELP);
        check("hello",null);
        System.out.println("11 checks passed");
    }
}
