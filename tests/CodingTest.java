import app.kun.offline.Coding;
import java.util.*;
import java.nio.file.*;

public class CodingTest {
    static Map<String,String> store=new HashMap<>();
    static String ask(String q){return Coding.reply(q,store);}
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        check(ask("area 35 x 50")==null);
        check(ask("Python mein 35 x 50 ka area nikalo").equals(ask("code python area 35 50")));
        check(ask("python رقبہ ۳۵ ۵۰").equals(ask("code python area 35 50")));
        check(ask("java क्षेत्रफल ३५ ५०").equals(ask("code java area 35 50")));
        check(ask("python area sum 2 3").startsWith("Choose"));
        check(ask("java js sort 4 2").startsWith("Choose"));
        check(ask("learn sum amounts milao").startsWith("Learned"));
        check(ask("python amounts milao 1 2").equals(ask("python sum 1 2")));
        check(ask("unlearn amounts milao").startsWith("Phrase removed"));
        check(ask("python amounts milao 1 2")==null);
        check(ask("debug python\nif x > 0\n    print(x)").startsWith("Line 1"));
        check(ask("debug java\n// }\nint x = (1;").startsWith("Line 2"));
        check(ask("debug js\nconsole.log(')'); /* [ */").startsWith("No obvious"));
        check(ask("debug python\nprint('hello') # )").startsWith("No obvious"));
        check(ask("debug python\n([)]").contains("Unexpected"));
        check(ask("convert 1750 sqft sqm").endsWith("162.58032 sqm"));
        check(ask("convert 1000 litre m3").endsWith("1 m3"));
        check(ask("convert 100 ft sqft").startsWith("Use matching"));
        check(ask("budget 1200000 40 30 20 10").contains("₹480000.00"));
        check(ask("budget 100 70 20").contains("Entered: 90"));
        check(ask("unique\nabc\ndef\nabc").equals("abc\ndef"));
        check(ask("stats\nHello KUN").contains("Words: 2"));
        check(ask("العربية").contains("مهارات"));
        check(ask("بايثون مجموع ٩ ٢ ٤").equals(ask("python sum 9 2 4")));
        check(ask("جافا حلقة ٥").equals(ask("java loop 5")));
        check(ask("جافا سكريبت ترتيب ٩ ٢ ٤").equals(ask("js sort 9 2 4")));
        check(ask("حول ١٧٥٠ قدم مربع إلى متر مربع").contains("162.58032"));
        check(ask("ميزانية ١٠٠ ٤٠ ٦٠").contains("المجموع"));
        check(ask("افحص بايثون\nif a > 1").contains("السطر"));
        check(ask("إجابة بايثون ١٥").contains("صحيحة"));
        check(ask("مساحة ٣٥ × ٥٠")==null);
        check(ask("hello")==null);
        check(ask("code java area 2;exit 3").contains("Offline coding"));
        check(ask("code js loop 1001").contains("limit"));
        check(ask("code python fee 100 101").contains("limit"));
        check(ask("teach Python Foo\nprint('Hi')").startsWith("Saved"));
        check(ask("teach python foo\npass").startsWith("Already"));
        check(ask("recall python foo").equals("print('Hi')"));
        check(ask("recall java foo").startsWith("No saved"));
        check(ask("forget python foo").startsWith("Removed") && store.isEmpty());
        check(ask("teach js demo\n"+"x".repeat(3001)).startsWith("Add"));
        for(int i=0;i<50;i++)ask("teach js s"+i+"\nx");
        check(ask("teach js extra\ny").startsWith("50 snippets"));
        for(String lang:new String[]{"python","java","javascript"}){
            check(ask("quiz "+lang).contains("Output"));
            check(ask("answer "+lang+" 0").startsWith("Try"));
            check(ask("answer "+lang+(lang.equals("python")?" 15":" 12")).startsWith("Correct"));
            for(String topic:new String[]{"area 999999 999999","loop 5","fee 1200 5","sum 9 2 4","max 9 2 4","sort 9 2 4","average 9 2 4"}){
                String code=ask("code "+lang+" "+topic);
                if(args.length>0)Files.writeString(Path.of(args[0],lang+topic.split(" ")[0]),code);
                check(code.contains("print")||code.contains("console.log"));
            }
        }
        System.out.println("Coding checks passed");
    }
}
