import app.kun.offline.SiteMath;
public class SiteMathTest {
    static void check(String q,String expected) {
        String actual=SiteMath.answer(q);
        if (!java.util.Objects.equals(actual,expected)) throw new AssertionError(q+" -> "+actual);
    }
    public static void main(String[] args) {
        check("احسب المساحة ٣٥ في ٥٠","1750 ft² = 162.58032 m²");
        check("٥٪ من ٢١٠٠٠٠","10500");
        expect(SiteMath.calculate("تقدير ٣٥ × ٥٠ @ ١٢٠٠ + ٥٪",null),"INR","2205000");
        expect(SiteMath.calculate("تكلفة السابق بسعر ١٢٠٠",SiteMath.calculate("مساحة ٣٥ × ٥٠",null)),"INR","2100000");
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
        SiteMath.Result area=SiteMath.calculate("area 35x50",null);
        SiteMath.Result cost=SiteMath.calculate("cost last @ 1200",area);
        expect(cost,"INR","2100000");
        expect(SiteMath.calculate("5% of last",cost),"INR","105000");
        expect(SiteMath.calculate("estimate 35 x 50 @ 1200 + 5%",null),"INR","2205000");
        expect(SiteMath.calculate("تخمینہ ۳۵ × ۵۰ @ ۱۲۰۰ + ۵٪",null),"INR","2205000");
        expect(SiteMath.calculate("estimate 10.5x2 @ 1.25",null),"INR","26.25");
        expect(SiteMath.calculate("estimate 1x1 @ 0.1 + 0.1%",null),"INR","0.1001");
        check("estimate 0 x 5 @ 100","Dimensions and rate must be positive.");
        check("estimate 10x20 metres @ 100",SiteMath.HELP);
        check("cost last @ 50","Calculate an area first, e.g. area 35 x 50");
        check("5% of last","Calculate a cost or estimate first.");
        expect(SiteMath.calculate("cost last @ 20",cost),"","");
        expect(SiteMath.calculate("5% of last",area),"","");
        expect(SiteMath.calculate("5% of last",new SiteMath.Result("","INR","NaN")),"","");
        for(int i=1;i<=100;i++) {
            SiteMath.Result a=SiteMath.calculate("area "+i+"x10",null);
            SiteMath.Result b=SiteMath.calculate("cost last @ 25",a);
            expect(SiteMath.calculate("4% of last",b),"INR",Integer.toString(10*i));
        }
        System.out.println("28 cases and 100 chained calculations passed");
    }
    static void expect(SiteMath.Result result,String unit,String value) {
        if (!unit.equals(result.unit)||!value.equals(result.value))throw new AssertionError(result.text);
    }
}

