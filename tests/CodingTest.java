import app.kun.offline.Coding;
import java.util.*;
import java.nio.file.*;

public class CodingTest {
    static Map<String,String> store=new HashMap<>();
    static String ask(String q){return Coding.reply(q,store);}
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        check(ask("area 35 x 50")==null);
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
            for(String topic:new String[]{"area 999999 999999","loop 5","fee 1200 5"}){
                String code=ask("code "+lang+" "+topic);
                if(args.length>0)Files.writeString(Path.of(args[0],lang+topic.split(" ")[0]),code);
                check(code.contains("print")||code.contains("console.log"));
            }
        }
        System.out.println("Coding checks passed");
    }
}
