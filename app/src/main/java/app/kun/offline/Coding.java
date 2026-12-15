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
    private static final String TOOLS="\nconvert 100 sqft sqm · convert 10 ft m · convert 2 m3 litre\nbudget 1200000 40 30 20 10\nType stats or unique, then paste text on the next line.";
    private static String utility(String cmd,String[] lines){
        if(cmd.equals("stats")||cmd.equals("unique")){
            if(lines.length<2 || lines[1].trim().isEmpty())return TOOLS;
            String text=lines[1].trim();
            String[] rows=text.split("\\r?\\n");
            if(cmd.equals("unique"))return String.join("\n",new java.util.LinkedHashSet<>(java.util.Arrays.asList(rows)));
            return "Lines: "+rows.length+" • Words: "+text.split("(?U)\\s+").length+" • Code points: "+text.codePointCount(0,text.length());
        }
        if(lines.length>1)return null;
        String[] parts=cmd.split(" ");
        if(parts[0].equals("convert")){
            if(parts.length!=4||!parts[1].matches("[0-9]{1,12}(?:\\.[0-9]{1,6})?"))return TOOLS;
            String[] units={"mm","cm","m","ft","in","sqft","sqm","sqyd","acre","ha","m3","litre","ft3"};
            String[] scale={"0.001","0.01","1","0.3048","0.0254","0.09290304","1","0.83612736","4046.8564224","10000","1","0.001","0.028316846592"};
            int a=java.util.Arrays.asList(units).indexOf(parts[2]),b=java.util.Arrays.asList(units).indexOf(parts[3]);
            if(a<0||b<0||a/5!=b/5)return "Use matching units: mm cm m ft in / sqft sqm sqyd acre ha / m3 litre ft3";
            java.math.BigDecimal out=new java.math.BigDecimal(parts[1]).multiply(new java.math.BigDecimal(scale[a]))
                .divide(new java.math.BigDecimal(scale[b]),java.math.MathContext.DECIMAL64);
            return parts[1]+" "+parts[2]+" ≈ "+out.stripTrailingZeros().toPlainString()+" "+parts[3];
        }
        if(parts[0].equals("budget")){
            if(parts.length<4||parts.length>12||!parts[1].matches("[0-9]{1,12}"))return TOOLS;
            int sum=0;
            StringBuilder result=new StringBuilder();
            for(int i=2;i<parts.length;i++){
                if(!parts[i].matches("[0-9]{1,3}"))return TOOLS;
                int pct=Integer.parseInt(parts[i]);sum+=pct;
                result.append("Part ").append(i-1).append(" (").append(pct).append("%) ₹")
                    .append(java.math.BigDecimal.valueOf(Long.parseLong(parts[1])*pct,2).toPlainString()).append("\n");
            }
            if(sum!=100)return "Percentages must total 100. Entered: "+sum;
            return result+"Total ₹"+parts[1];
        }
        return null;
    }
    private static final String GUIDE="KUN • Offline coding\nTry: Python mein 35 x 50 ka area nikalo, Java loop 5, JS sort 9 2 4, python average 5 9, java sum 2 3, python max 4 8.\nDebug: send debug python, debug java or debug js with code on the next line.\nOptional: learn sum total jodo · skills · unlearn total jodo";
    private static final String[][] BUILTIN={
        {"area","area","rakba","رقبہ","क्षेत्रफल","square feet"},
        {"loop","loop","repeat","baar","بار","बार"},
        {"fee","fee","fees","commission","फीस","فیس"},
        {"sum","sum","total","jodo","jama","جمع","जोड़"},
        {"max","max","maximum","largest","sabse bada","सबसे बड़ा"},
        {"average","average","mean","ausat","اوسط","औसत"},
        {"sort","sort","ascending","order numbers","ترتیب","क्रम"}
    };
    private static String listProgram(String lang,String topic,java.util.List<String> values){
        String nums=String.join(", ",values);
        boolean avg=topic.equals("average"),sort=topic.equals("sort"),max=topic.equals("max");
        if(lang.equals("python"))return "values = ["+nums+"]\nprint("+
            (avg?"sum(values) / len(values)":sort?"sorted(values)":max?"max(values)":"sum(values)")+")";
        if(lang.equals("js"))return "const values = ["+nums+"];\nconsole.log("+
            (sort?"values.sort((a,b) => a-b)":max?"Math.max(...values)":"values.reduce((a,b) => a+b, 0)"+(avg?" / values.length":""))+");";
        String result=sort?"Arrays.sort(values);\n        System.out.println(Arrays.toString(values));":
            "System.out.println(Arrays.stream(values)."+(avg?"average().getAsDouble()":max?"max().getAsInt()":"sum()")+");";
        return "import java.util.Arrays;\npublic class Main {\n    public static void main(String[] args) {\n        int[] values = {"+nums+"};\n        "+result+"\n    }\n}";
    }
    private static String review(String lang,String code){
        boolean py=lang.equals("python"),block=false;
        StringBuilder open=new StringBuilder();
        int[] at=new int[code.length()+1];
        String[] rows=code.split("\\n",-1);
        for(int r=0;r<rows.length;r++){
            String line=rows[r],where="Line "+(r+1)+": ";
            char quote=0;
            StringBuilder visible=new StringBuilder();
            for(int i=0;i<line.length();i++){
                char c=line.charAt(i);
                if(block){if(line.startsWith("*/",i)){block=false;i++;}continue;}
                if(quote!=0){if(c=='\\')i++;else if(c==quote)quote=0;continue;}
                if(py && c=='#' || !py && line.startsWith("//",i))break;
                if(!py && line.startsWith("/*",i)){block=true;i++;continue;}
                if(c=='"'||c==39||c==96){
                    if(c==96||line.startsWith("\"\"\"",i)||line.startsWith("'''",i))return "Multiline strings and templates need manual review.";
                    quote=c;visible.append('s');continue;
                }
                visible.append(c);
                int close=")]}".indexOf(c);
                if("([{".indexOf(c)>=0){at[open.length()]=r+1;open.append(c);}
                if(close>=0){
                    if(open.length()==0||open.charAt(open.length()-1)!="([{".charAt(close))return where+"Unexpected "+c+". Check bracket order.";
                    open.setLength(open.length()-1);
                }
            }
            if(quote!=0)return where+"Check the closing quote.";
            String clean=visible.toString().trim();
            if(py && open.length()==0 && clean.matches("(if|elif|for|while|def|class)\\s+[^:]+")&&!clean.endsWith("\\"))return where+"Check for a missing : after the header.";
        }
        if(block)return "Close the block comment with */";
        if(open.length()>0)return "Line "+at[open.length()-1]+": Missing "+")]}".charAt("([{".indexOf(open.charAt(open.length()-1)));
        return "No obvious bracket, quote or header issue. Limited scan only. Code was not run.";
    }
    private static String route(String cmd,Map<String,String> memory){
        if(cmd.equals("skills")){
            java.util.Map<String,String> saved=new java.util.TreeMap<>();
            for(String k:memory.keySet())if(k.startsWith("@"))saved.put(k.substring(1),memory.get(k));
            return GUIDE+TOOLS+"\nCustom phrases: "+saved;
        }
        if(cmd.startsWith("learn ")||cmd.startsWith("unlearn ")){
            boolean remove=cmd.startsWith("unlearn ");
            String[] parts=cmd.split(" ",remove?2:3);
            if(parts.length!=(remove?2:3))return GUIDE;
            String phrase=parts[parts.length-1];
            if(!phrase.matches("[\\p{L}\\p{M} ]{2,48}"))return GUIDE;
            if(remove)return memory.remove("@"+phrase)==null?"Unknown phrase":"Phrase removed. Chat copies remain.";
            for(String[] row:BUILTIN)if(row[0].equals(parts[1])){
                if(memory.size()>=50)return "Memory full. Remove an example first.";
                memory.put("@"+phrase,row[0]);return "Learned: "+phrase+" → "+row[0];
            }
            return GUIDE;
        }
        StringBuilder digits=new StringBuilder();
        for(char c:cmd.toCharArray()){
            int d=Character.digit(c,10);
            digits.append(d<0?c:(char)('0'+d));
        }
        String s=" "+digits.toString().replaceAll("([0-9])\\s*[x×]\\s*(?=[0-9])","$1 ").replaceAll(" +"," ")+" ";
        String lang=null;
        for(String name:new String[]{"python","java","js"})if(s.contains(" "+name+" ")){
            if(lang!=null)return "Choose one language: python, java or js.";
            lang=name;
        }
        if(lang==null)return null;
        java.util.Set<String> topics=new java.util.TreeSet<>();
        for(String[] row:BUILTIN)for(int i=1;i<row.length;i++)if(s.contains(" "+row[i]+" "))topics.add(row[0]);
        for(String key:memory.keySet())if(key.startsWith("@")&&s.contains(" "+key.substring(1)+" "))topics.add(memory.get(key));
        if(topics.isEmpty())return null;
        if(topics.size()>1)return "Choose one task: "+topics;
        if(!s.matches("[\\p{L}\\p{M} 0-9?]+"))return GUIDE;
        String topic=topics.iterator().next();
        java.util.List<String> values=new java.util.ArrayList<>();
        for(String token:s.trim().split(" ")){
            if(token.matches("[0-9]{1,6}"))values.add(String.valueOf(Integer.parseInt(token)));
            else if(token.matches(".*[0-9].*"))return GUIDE;
        }
        if(values.size()>50)return GUIDE;
        if(topic.matches("area|fee|loop")){
            if(values.size()!=(topic.equals("loop")?1:2))return GUIDE;
            return reply("code "+lang+" "+topic+" "+String.join(" ",values),memory);
        }
        return values.isEmpty()?GUIDE:listProgram(lang,topic,values);
    }
    private static final String AR_HELP="مهارات كُن دون إنترنت\nاكتب أحد الأمثلة التالية وعدّل الأرقام حسب حاجتك.\n\nبايثون مجموع ٩ ٢ ٤\nجافا حلقة ٥\nجافا سكريبت ترتيب ٩ ٢ ٤\nبايثون متوسط ٣ ٧\nاختبار بايثون\nافحص بايثون (ضع الكود في السطر التالي)\n\nمساحة ٣٥ × ٥٠\nتكلفة السابق @ ١٢٠٠\n٥٪ من السابق\nتقدير ٣٥ × ٥٠ @ ١٢٠٠ + ٥٪\nحول ١٧٥٠ قدم مربع إلى متر مربع\nميزانية ١٢٠٠٠٠ ٤٠ ٣٠ ٢٠ ١٠\n\nالأبعاد بالقدم والمبالغ بالروبية الهندية. فحص الكود مبدئي ولا يشغّله.";
    private static String arabicCommand(String header){
        String s=header.trim().replaceAll("[ً-ْـ؜]","").replaceAll("\\s+"," ");
        if(s.matches("العربية|عربي|مساعدة|المهارات|مهارات|برمجة"))return AR_HELP;
        if(!s.matches(".*[ء-ي].*") || s.matches("(?i)(learn|unlearn|teach|recall|forget) .*"))return header;
        s=s.replace("جافا سكريبت","js").replace("جافا سكربت","js").replace("جافاسكريبت","js")
           .replace("قدم مربع","sqft").replace("متر مربع","sqm").replace("متر مكعب","m3");
        String[] tokens=s.split(" ");
        for(int i=0;i<tokens.length;i++){
            tokens[i]=switch(tokens[i]){
                case "بايثون","بايتون","ببايثون" -> "python";
                case "جافا","بجافا" -> "java";
                case "جافاسكربت" -> "js";
                case "مجموع","جمع","المجموع" -> "sum";
                case "متوسط","المتوسط" -> "average";
                case "أكبر","اكبر","الأكبر" -> "max";
                case "ترتيب","رتب","فرز" -> "sort";
                case "مساحة","المساحة" -> "area";
                case "حلقة","تكرار" -> "loop";
                case "عمولة","رسوم" -> "fee";
                case "كود" -> "code";
                case "افحص","فحص" -> "debug";
                case "اختبار" -> "quiz";
                case "إجابة","اجابة" -> "answer";
                case "حول","تحويل" -> "convert";
                case "ميزانية" -> "budget";
                case "متر" -> "m";
                case "قدم" -> "ft";
                case "لتر" -> "litre";
                case "إلى","الى","اكتب","بلغة","احسب" -> "";
                default -> tokens[i];
            };
        }
        StringBuilder result=new StringBuilder();
        for(char c:String.join(" ",tokens).replace('٫','.').toCharArray()){
            int digit=Character.digit(c,10);
            result.append(digit<0?c:(char)('0'+digit));
        }
        return result.toString().trim().replaceAll("\\s+"," ");
    }
    public static String reply(String raw, Map<String,String> memory) {
        int pos=raw.indexOf('\n');
        String original=pos<0?raw:raw.substring(0,pos);
        String translated=arabicCommand(original);
        if(translated.equals(AR_HELP))return AR_HELP;
        String response=dispatch(translated+(pos<0?"":raw.substring(pos)),memory);
        if(response==null || original.equals(translated) || !original.matches(".*[ء-ي].*"))return response;
        if(response.equals(GUIDE)||response.equals(TOOLS)||response.equals(HELP))return AR_HELP;
        if(translated.startsWith("quiz "))return response.replace("Output kya hoga?","ما الناتج؟").replace("Reply: answer","للإجابة اكتب: إجابة");
        if(translated.startsWith("answer "))return response.startsWith("Correct.")?"إجابة صحيحة!":"حاول مرة أخرى.";
        if(translated.startsWith("budget "))return response.replace("Part ","الجزء ").replace("Total ","المجموع ").replace("Percentages must total 100. Entered: ","يجب أن يكون مجموع النسب ١٠٠. المجموع الحالي: ");
        if(translated.startsWith("debug "))return response.replace("Line ","السطر ").replace("Check for a missing : after the header.","تحقق من وجود النقطتين في نهاية السطر.").replace("No obvious bracket, quote or header issue. Limited scan only. Code was not run.","لم يظهر خطأ واضح في الفحص المبدئي. لم يتم تشغيل الكود.");
        return response;
    }
    private static String dispatch(String raw, Map<String,String> memory) {
        String[] lines=raw.split("\\r?\\n",2);
        String cmd=lines[0].trim().toLowerCase(Locale.ROOT).replaceAll("\\s+"," ")
                .replaceAll("\\bjavascript\\b","js");
        String extra=utility(cmd,lines);
        if(extra!=null)return extra;
        if(cmd.matches("debug (python|java|js)"))return lines.length==2?review(cmd.substring(6),lines[1]):GUIDE;
        if(cmd.equals("coding")||cmd.equals("code"))return GUIDE+"\\n"+HELP;
        if(lines.length==1 && !TASK.matcher(cmd).matches() && !cmd.matches("(teach|recall|forget|quiz|answer)( .*)?")){
            String routed=route(cmd,memory);
            if(routed!=null)return routed;
        }
        if(!cmd.matches("(code|coding|quiz|answer|teach|recall|forget)( .*)?"))return null;
        Matcher saved=NAME.matcher(cmd);
        if(saved.matches()){
            String key=saved.group(2)+"/"+saved.group(3);
            if(saved.group(1).equals("teach")){
                if(lines.length!=2 || lines[1].trim().isEmpty() || lines[1].length()>3000)
                    return "Add 1–3000 characters of code on the next line.";
                if(memory.containsKey(key))return "Already saved. Forget it first to replace it.";
                if(memory.size()>=50)return "50 snippets or phrases saved. Forget one first.";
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
