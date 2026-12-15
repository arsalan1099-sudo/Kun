package app.kun.offline;

import java.util.Locale;
import java.util.Map;
import java.util.regex.*;

public final class Coding {
    private Coding() {}
    static final String HELP = "KUN • Offline coding\ncode python area 35 50\ncode java loop 5\ncode js fee 1200 5\nquiz python\nanswer python 15\n\nLanguages: python, java, js. Topics: area, loop, fee.\nSave a snippet with teach python name followed by a new line and code. Use recall python name or forget python name. Saved snippets stay on this device across chats. Never store secrets.";
    private static final Pattern NAME=Pattern.compile("(teach|recall|forget) (python|java|js) ([a-z][a-z0-9_-]{0,30})");
    private static final Pattern TASK=Pattern.compile("code (python|java|js) (area|loop|fee)(?: ([0-9]{1,6})(?: ([0-9]{1,6}))?)?");
    private static final Pattern QUIZ=Pattern.compile("(quiz|answer) (python|java|js)(?: ([0-9]{1,8}))?");
    public static String reply(String raw, Map<String,String> memory) {
        String[] lines=raw.split("\\r?\\n",2);
        String cmd=lines[0].trim().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ")
                .replaceAll("\\bjavascript\\b","js");
        if(!cmd.matches("(code|coding|quiz|answer|teach|recall|forget)( .*)?"))return null;
        Matcher saved=NAME.matcher(cmd);
        if(saved.matches()){
            String key=saved.group(2)+"/"+saved.group(3);
            if(saved.group(1).equals("teach")){
                if(lines.length!=2 || lines[1].trim().isEmpty() || lines[1].length()>3000)
                    return "Add 1–3000 characters of code on the next line.";
                if(memory.containsKey(key))return "Already saved. Forget it first to replace it.";
                if(memory.size()>=50)return "50 snippets saved. Forget one first.";
                memory.put(key,lines[1]);
                return "Saved "+key+" on this device. Unverified code. Chat history also retains your message.";
            }
            if(lines.length!=1)return HELP;
            if(!memory.containsKey(key))return "No saved snippet for "+key;
            if(saved.group(1).equals("forget")){
                memory.remove(key);
                return "Removed "+key+" from snippets. Existing chat copies remain.";
            }
            return memory.get(key);
        }
        if(lines.length!=1)return HELP;
        Matcher q=QUIZ.matcher(cmd);
        if(q.matches()){
            String lang=q.group(2);
            boolean python=lang.equals("python"), java=lang.equals("java");
            int result=python?15:12;
            String explain=python?"range(1, 6) includes 1 through 5.":java?"3 * 4 multiplies the two integers.":"The loop adds 2, 4 and 6.";
            if(q.group(1).equals("quiz"))return "Output kya hoga?\n"+(python?"print(sum(range(1, 6)))":java?"System.out.println(3 * 4);":"let s=0; for(let i=2;i<=6;i+=2) s+=i; console.log(s);")+"\nReply: answer "+lang+" <number>";
            if(q.group(3)==null)return HELP;
            return (Integer.parseInt(q.group(3))==result?"Correct. ":"Try again. ")+explain;
        }
        Matcher task=TASK.matcher(cmd);
        if(!task.matches())return HELP;
        String lang=task.group(1), topic=task.group(2);
        boolean loop=topic.equals("loop"), fee=topic.equals("fee");
        if(loop && task.group(4)!=null || !loop && task.group(3)!=null && task.group(4)==null)return HELP;
        int a=task.group(3)==null?(loop?5:fee?1200:35):Integer.parseInt(task.group(3));
        int b=task.group(4)==null?(fee?5:50):Integer.parseInt(task.group(4));
        if(a<1 || loop && a>1000 || fee && b>100 || !loop && !fee && b==0)return "Use positive whole numbers. Loop limit 1000. Fee percentage 0–100.";
        String expr=fee?a+" * "+b+" / 100.0":a+" * "+b;
        String name=fee?"fee":"area";
        if(lang.equals("python"))return loop?"for i in range(1, "+(a+1)+"):\n    print(i)":name+" = "+expr+"\nprint("+name+")";
        if(lang.equals("js"))return loop?"for (let i=1; i<="+a+"; i++) console.log(i);":"const "+name+" = "+expr+";\nconsole.log("+name+");";
        String body=loop?"for (int i=1; i<="+a+"; i++) System.out.println(i);":
            (fee?"double ":"long ")+name+" = "+a+"L * "+b+(fee?" / 100.0":"")+";\n        System.out.println("+name+");";
        return "public class Main {\n    public static void main(String[] args) {\n        "+body+"\n    }\n}";
    }
}
