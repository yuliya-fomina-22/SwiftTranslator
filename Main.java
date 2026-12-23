import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class Main {
    private static final String FILE_NAME = "test4.txt";

    public static void main(String[] args) throws IOException {
        List<String> input = Files.readAllLines(Path.of(FILE_NAME));
        SwiftLexer analyzer = new SwiftLexer();

//      LL
        analyzer.analyzer(input);
        System.out.println("-----ЛЕКСЕМЫ----");
        analyzer.getLexicalTable().forEach(System.out::println);
        System.out.println("-----ТОКЕНЫ-----");
        analyzer.getTokenTable().forEach(System.out::println);
//        LL sintAnaliz = new LL(SwiftLexer.tokensTable);
//        sintAnaliz.result();
//

        //семантика 5 лаба
//        lb5 sintAnaliz = new lb5(SwiftLexer.tokensTable, SwiftLexer.getIdentifiers());
//        sintAnaliz.result();

        SyntaxLL sintAnaliz = new SyntaxLL(SwiftLexer.tokensTable, SwiftLexer.getIdentifiers());
        System.out.println(sintAnaliz.result());
//        System.out.println(sintAnaliz.resultGen());

        //LR
//        SL analyzer = new SL();

//        LR_ sintLR = new LR_(SL.tokensTable);
//        int result = sintLR.sintax();
////// Выводим результат
//        if (result == 0) {
//            System.out.println("Синтаксический анализ завершён успешно!");
//        } else {
//            System.out.println("Ошибка синтаксического анализа!");
//            System.out.println("Код ошибки: " + result);
//
//            System.out.println("Текущее состояние: " + sintLR.stateStack.peek());
//            System.out.println("Позиция токена: " + sintLR.index);
//
//            if (sintLR.index < SwiftLexer.tokensTable.size()) {
//                Token errorToken = SwiftLexer.tokensTable.get(sintLR.index);
//
//                System.out.println("Неожиданный токен: " + errorToken.value);
//                System.out.println("Тип токена: " + errorToken.token);
//            } else {
//                System.out.println("Неожиданный конец входной последовательности.");
//            }
//        }
//    }
}}