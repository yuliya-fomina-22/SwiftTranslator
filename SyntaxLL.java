import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
//if_icmpeq	value1 == value2	equal — равно
//if_icmplt	value1 < value2	less than — меньше
//if_icmpge	value1 >= value2	greater or equal — больше или равно
//if_icmpgt	value1 > value2	greater than — больше
//если -1 то успех, число - ошибка
public class SyntaxLL {
    List<Token> output;

    int index;

    private List<String> id;

    private Deque<String> operStack = new ArrayDeque<>();

    private List<String> poliz = new ArrayList<>();

    private List<Integer> variants = new ArrayList<>();
    private final int DECLARED = 1;      // 0001 обьявлена
    private final int INITIALIZED = 2;   // 0010 инициализировнв есть значение
    private final int CONSTANT = 4;      // 0100 константа
    private final int INT_TYPE = 8;      // 1000 тип int


    //генерация
    private int labelCounter  = 1;
//    private Deque<String> switchIdStack = new ArrayDeque<>();
    private Deque<Integer> switchIndexStack = new ArrayDeque<>();
    private Deque<String> endLabelStack = new ArrayDeque<>();
    private Deque<String> caseLabelStack = new ArrayDeque<>();
    private boolean lastWasRange = false;
    private boolean lastRangeInclusive = false;
    private int lastRangeHi = 0;


    private PrintWriter resFile;



    public SyntaxLL(List<Token> output, List<String> id) {
        this.output = output;
        index = 0;
        this.id = id;

        for (int i = 0; i < id.size(); i++){
            variants.add(0);
        }//для уже полученного списка ид заполняем

        try{
            resFile = new PrintWriter(new FileWriter("resultGen.txt"));
        }
        catch (IOException e){
            throw new RuntimeException("Не удалось записать в файл");
        }
    }


    public String result(){
        StringBuilder sb = new StringBuilder();
        int kod = prog();

        if (kod == -1) {
            sb.append("Синтаксический анализ завершён успешно\n");
            sb.append("Полиз:\n");

            for (String s : poliz) {
                sb.append(s).append(' ');
            }

        } else {
            String errorType = (kod >= 70 && kod <= 73)
                    ? "Семантическая ошибка: "
                    : "Синтаксическая ошибка: ";
            sb.append(errorType)
                    .append(errorText(kod))
                    .append(", был введен: ")
                    .append(output.get(index).token)
                    .append(" на ")
                    .append(index)
                    .append('\n');
        }
        resFile.close();
        return sb.toString();
    }

//    public String resultGen(){
//        StringBuilder sb = new StringBuilder();
//        sb.append("Генерация:\n");
////        for (String r : rez) {
////            sb.append(r).append('\n');
////        }
//
//        return sb.toString();
//    }



    //<прог> ::= <спис_опер> $
    public int prog() {
        return spis_oper();
    }

    //<спис_опер> ::= <опер> <X>
    public int spis_oper() {
        int kod = oper();
        if (kod >= 0) return kod;

        kod = p_X();
        if (kod >= 0) return kod;

        return -1;
    }

    //<опер> ::= <опис>
    //<опер> ::= <выбор>
    //<опер> ::= <назначение>
    public int oper() {
        Token tmp = output.get(index);
        switch (tmp.token) {
            case LET,VAR:  return opis();
            case SWITCH:  return vybor();
            case IDENTIFIER:  return naznach();
            case HASH: {index++; return oper();}
            default:return 10;
        }
    }

    //<X> ::= # <опер> <X> # var let switch id
    //<X> ::= ε            # } case default EOF
    public int p_X() {
        Token tmp = output.get(index);
        if (tmp.token == TokenType.RBRACE ||
                tmp.token == TokenType.EOF ||
                tmp.token == TokenType.CASE ||
                tmp.token == TokenType.DEFAULT) {
            return -1;
        }

        if (tmp.token != TokenType.HASH) {
            return 35;
        }

        Token next = output.get(index + 1);

        if (next.token == TokenType.CASE || next.token == TokenType.DEFAULT || next.token == TokenType.RBRACE) {
            return -1;
        }

        if (next.token == TokenType.EOF) {
            index++;
            return -1;
        }

        index++;

        int kod = oper();
        if (kod >= 0) return kod;

        return p_X();
    }

    //<опис> ::= var id : Int
    //<опис> ::= let id : Int = <выраж>
    public int opis() {
        Token tmp = output.get(index);
        if (tmp.token == TokenType.VAR) {
            index++;
            if (output.get(index).token != TokenType.IDENTIFIER) return 50;

            //D1
            int idIndex = output.get(index).index;

            index++;
            if (output.get(index).token != TokenType.COLON) return 37;
            index++;
            if (output.get(index).token != TokenType.INT) return 14;

 
            //D2
            if(variants.get(idIndex) != 0){
                return 71; // переменная уже объявлена
            }
            variants.set(idIndex, DECLARED | INT_TYPE);

            index++;

            if (output.get(index).token == TokenType.ASSIGN) {
                index++;

                int polizStart = poliz.size();
                boolean singleNumber = output.get(index).token == TokenType.LITERAL;

                int kod = vyraj();
                if (kod >= 0) return kod;

                if (singleNumber && poliz.size() == polizStart + 1) {
                    poliz.remove(polizStart);
                }
                resFile.println("istore "+ idIndex);

                variants.set(idIndex, variants.get(idIndex) | INITIALIZED);


            }

            return -1;
        }
        else if (tmp.token == TokenType.LET) {

            index++;
            if (output.get(index).token != TokenType.IDENTIFIER) return 50;

            //D1
            int idIndex = output.get(index).index;

            index++;
            if (output.get(index).token != TokenType.COLON) return 37;
            index++;
            if (output.get(index).token != TokenType.INT) return 14;

            //D2
            if(variants.get(idIndex) != 0){
                return 71;// переменная уже объявлена
            }

            variants.set(idIndex, DECLARED | INT_TYPE | CONSTANT);

            index++;
            if (output.get(index).token != TokenType.ASSIGN) return 38;
            index++;

            int polizStart = poliz.size();

            boolean singleNumber = output.get(index).token == TokenType.LITERAL;

            int kod = vyraj();
            if (kod >= 0) return kod;

            if (singleNumber && poliz.size() == polizStart + 1) {
                poliz.remove(polizStart);
            }

            resFile.println("istore "+ idIndex);

            //D3
            variants.set(idIndex, variants.get(idIndex) | INITIALIZED);

            return -1;
        }
        return 10;
    }

    //<выбор> ::= switch id {<#><спис_случаев> <н.усл><#>}
    public int vybor() {

        Token tmp = output.get(index);


        if(tmp.token != TokenType.SWITCH) return 11;
        index++;
        if (output.get(index).token != TokenType.IDENTIFIER) return 50;

        //
        int idIndex = output.get(index).index;

        //D4
        if((variants.get(idIndex) & DECLARED) == 0) return 70;// переменная не объявлена
        if ((variants.get(idIndex) & INITIALIZED) == 0) return 73;//не присв значение

        index++;
        if (output.get(index).token != TokenType.LBRACE) return 32;
        index++;

        switchIndexStack.push(idIndex);
        endLabelStack.push("L" + (++labelCounter));

        int kod = hash();
        if (kod >= 0) return kod;

        kod = spis_slych();
        if (kod >= 0) return kod;

        kod = hash();
        if (kod >= 0) return kod;

        kod = n_ysl();
        if (kod >= 0) return kod;

        kod = hash();
        if (kod >= 0) return kod;

        if (output.get(index).token != TokenType.RBRACE) return 33;
        index++;
        resFile.println(endLabelStack.pop());
        switchIndexStack.pop();

        return -1;
    }

    //<назначение> ::= id = <выраж>
    public int naznach() {
        Token tmp = output.get(index);
        if(tmp.token != TokenType.IDENTIFIER) return 50;

        //D4
        int idIndex = output.get(index).index;

        if ((variants.get(idIndex) & DECLARED) == 0) return 70;// переменная не объявлена
        if ((variants.get(idIndex) & CONSTANT) != 0) return 72;//константа initialized.get(idIndex)?

        index++;
        if (output.get(index).token != TokenType.ASSIGN) return 38;
        index++;


        int polizStart = poliz.size();
        boolean singleNumber = output.get(index).token == TokenType.LITERAL;

        int kod = vyraj();
        if (kod >= 0) return kod;

        if (singleNumber && poliz.size() == polizStart + 1) {
            poliz.remove(polizStart);
        }

        resFile.println("istore "+ idIndex);
        //D3
        variants.set(idIndex, variants.get(idIndex) | INITIALIZED);

        return -1;
    }

    //<спис_случаев> ::= <случай> <Y>
    public int spis_slych() {
        int kod;
        kod = clych();
        if (kod >= 0) return kod;

        return p_Y();
    }

    //<Y> ::= # <случай> <Y>   # case
    //<Y> ::= ε                # } default
    public int p_Y() {
        int kod = hash();
        if (kod >= 0) return kod;

        Token next = output.get(index);
        if(next.token == TokenType.RBRACE || next.token == TokenType.DEFAULT)  return -1;
        else{
            kod = clych();
            if (kod >= 0) return kod;
            return p_Y();
        }
    }


    //<случай> ::= case <спис_знач> : <#> <спис_опер>
    public int clych() {
        Token tmp = output.get(index);
        if (tmp.token != TokenType.CASE ) return 12;
        index++;

        String caseLabel = "L" + (++labelCounter);
        String nextCaseLabel = "L" + (++labelCounter);
        caseLabelStack.push(caseLabel);

        int kod = spis_znach();
        if (kod >= 0) return kod;

        if (output.get(index).token != TokenType.COLON) return 37;
        index++;

        kod = hash();
        if (kod >= 0) return kod;

        resFile.println("goto " + nextCaseLabel);
        resFile.println(caseLabel);

        kod = spis_oper();
        if (kod >= 0) return kod;

        resFile.println("goto " + endLabelStack.peek());
        resFile.println(nextCaseLabel);
        caseLabelStack.pop();

        return -1;
    }

    //<спис_знач> ::= <знач> <Z>
    public int spis_znach() {
        int kod = znach();
        if (kod >= 0) return kod;

        return p_Z();
    }

    //<знач> ::= lit <C>
    public int znach() {
        Token tmp = output.get(index);
        if (tmp.token != TokenType.LITERAL) return 51;
        int L = Integer.parseInt(tmp.value);
        index++;

        int kod = p_C();
        if (kod >= 0) return kod;

        if (lastWasRange) {
            int lR = lastRangeHi;
            String nextCheck = "L" + (++labelCounter);

            resFile.println("iload " + switchIndexStack.peek());
            resFile.println("bipush " + L);
            resFile.println("if_icmplt " + nextCheck);

            resFile.println("iload " + switchIndexStack.peek());
            resFile.println("bipush " + lR);

            if (lastRangeInclusive) {
                resFile.println("if_icmpgt " + nextCheck);
            } else {
                resFile.println("if_icmpge " + nextCheck);
            }

            resFile.println("goto " + caseLabelStack.peek());
            resFile.println(nextCheck);
        } else {
            resFile.println("iload " + switchIndexStack.peek());
            resFile.println("bipush " + L);
            resFile.println("if_icmpeq " + caseLabelStack.peek());
        }


        return -1;
    }

    //<Z> ::= , <знач> <Z>
    //<Z> ::= ε
    public int p_Z(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.COMMA) {
            index++;
            int kod = znach();
            if (kod >= 0) return kod;
            return p_Z();
        }
        return -1;
    }

    //<выраж> ::= <терм> <B>
    public int vyraj(){
        int kod = term();
        if (kod >= 0) return kod;

        return p_B();
    }

    //<C> ::= ε
    //<C> ::= ... lit
    //<C> ::= ...<lit
    public int p_C(){
        Token tmp = output.get(index);

        lastWasRange = false;

        if (tmp.token == TokenType.RANGE_INCL) {
            index++;
            if (output.get(index).token != TokenType.LITERAL) return 51;

            lastWasRange = true;
            lastRangeInclusive = true;
            lastRangeHi = Integer.parseInt(output.get(index).value);

            index++;
            return -1;
        }
        else if (tmp.token == TokenType.RANGE_EXCL) {
            index++;
            if (output.get(index).token != TokenType.LITERAL) return 51;

            lastWasRange = true;
            lastRangeInclusive = false;
            lastRangeHi = Integer.parseInt(output.get(index).value);

            index++;
            return -1;
        }

        return -1;
    }


    //<B> ::= + <терм> <B>
    //<B> ::= - <терм> <B>
    //<B> ::= ε
    public int p_B(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.PLUS) {
            operStack.push("+");
            index++;
            int kod = term();
            if (kod >= 0) return kod;

            resFile.println("iadd");

            poliz.add(operStack.pop());
            return p_B();
        }
        if (tmp.token == TokenType.MINUS) {
            operStack.push("-");
            index++;
            int kod = term();
            if (kod >= 0) return kod;

            resFile.println("isub");

            poliz.add(operStack.pop());
            return p_B();
        }

        return -1;
    }



    //<терм> ::= <множ> <M>
    public int term(){
        int kod = mnoch();
        if (kod >= 0) return kod;
        return p_M();
    }


    //<M> ::= * <множ> <M>
    //<M> ::= / <множ> <M>
    //<M> ::= ε
    public int p_M(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.MULTIPLY) {
            operStack.push("*");
            index++;
            int kod = mnoch();
            if (kod >= 0) return kod;

            resFile.println("imul");

            poliz.add(operStack.pop());
            return p_M();
        }
        if (tmp.token == TokenType.DIVIDER) {
            operStack.push("/");
            index++;
            int kod = mnoch();
            if (kod >= 0) return kod;

            resFile.println("idiv");

            poliz.add(operStack.pop());
            return p_M();
        }

        return -1;
    }


    //<множ> ::= id
    //<множ> ::= lit
    //<множ> ::= (<выраж>)
    public int mnoch(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.IDENTIFIER){

            int idIndex = output.get(index).index;

//            if(type.get(idIndex) == null) return 70;//не объявлена
//            if (!initializ.get(idIndex)) return 73;// нет значения

            if ((variants.get(idIndex) & DECLARED) == 0) return 70;
            if ((variants.get(idIndex) & INITIALIZED) == 0) return 73;

            poliz.add(id.get(idIndex));
//            int polizStart = poliz.size();
//            boolean singleNumber = output.get(index).token == TokenType.LITERAL;
//
//            if (singleNumber && poliz.size() == polizStart + 1) {
//                poliz.remove(polizStart);
//            }
            //записываем в полиз знач перем

            resFile.println("iload "+ idIndex);
            index++;
            return -1;
        }
        if (tmp.token == TokenType.LITERAL){
            String value = output.get(index).value;
            poliz.add(value);//записываем в полиз число
            resFile.println("bipush "+ value);

            index++;
            return -1;
        }
        if (tmp.token == TokenType.LPAR) {
            index++;
            int kod = vyraj();
            if (kod >= 0) return kod;
            if (output.get(index).token == TokenType.RPAR){
                index++;
                return -1;
            }
        }
        return 51;
    }

    //<н.усл> ::= default : <#><спис_опер><#>
    //<н.усл> ::= ε

    public int n_ysl(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.DEFAULT) {

            index++;
            if (output.get(index).token == TokenType.COLON){
                index++;
                int kod = hash();
                if (kod >= 0) return kod;

                kod = spis_oper();
                if (kod >= 0) return kod;

                resFile.println("goto " + endLabelStack.peek());

                kod = hash();
                if (kod >= 0) return kod;

                return -1;
            }
        }
        return -1;
    }

    //<#> ::= #
    //<#> ::= ε
    public int hash(){
        Token tmp = output.get(index);
        if (tmp.token == TokenType.HASH) {
            index++;
            return -1;
        }
        return -1;
    }


    private static String errorText(int kod) {
        switch (kod) {
            case 10: return "ожидался var или неверное начало оператора";
            case 11: return "ожидался switch";
            case 12: return "ожидался case";
            case 13: return "ожидался default";
            case 14: return "ожидался Int";
            case 20: return "ожидался '/'";
            case 21: return "ожидался '+'";
            case 22: return "ожидался '-'";
            case 23: return "ожидался '*'";
            case 30: return "ожидалась '('";
            case 31: return "ожидалась ')'";
            case 32: return "ожидалась '{'";
            case 33: return "ожидалась '}'";
            case 35: return "ожидался '#'";
            case 36: return "ожидался ','";
            case 37: return "ожидался ':'";
            case 38: return "ожидался '='";
            case 40: return "ожидался '...'";
            case 41: return "ожидался '..<'";
            case 50: return "ожидался идентификатор";
            case 51: return "ожидался литерал";
            case 60: return "ожидался конец файла";
            case 70: return "переменная не объявлена";
            case 71: return "переменная уже объявлена";
            case 72: return "константа, нельзя изменять";
            case 73: return "переменная не имеет значения";
            default: return "неизвестная ошибка (" + kod + ")";
        }
    }
}
