import java.util.*;
//у идентификатора значащие 8 символов,
//идентификаторы чувствительные к регистру и длиной не более 12 символов.



public class SwiftLexer {
    private final Map<String, TokenType> specialWord = Map.of(
            "let", TokenType.LET,
            "var", TokenType.VAR,
            "switch", TokenType.SWITCH,
            "case", TokenType.CASE,
            "default", TokenType.DEFAULT,
            "Int", TokenType.INT
    );

    private final Map<Character, TokenType> separators = Map.ofEntries(
            Map.entry('-', TokenType.MINUS),
            Map.entry('+', TokenType.PLUS),
            Map.entry('/', TokenType.DIVIDER),
            Map.entry('*', TokenType.MULTIPLY),
            Map.entry('(', TokenType.LPAR),
            Map.entry(')', TokenType.RPAR),
            Map.entry('{', TokenType.LBRACE),
            Map.entry('}', TokenType.RBRACE),
            Map.entry('=', TokenType.ASSIGN),
            Map.entry(',', TokenType.COMMA),
            Map.entry(':', TokenType.COLON)
    );

    private final Map<String, TokenType> specialSymbols = Map.of(
            "...", TokenType.RANGE_INCL,
            "..<", TokenType.RANGE_EXCL
    );

    private static List<String> specialWordsList = List.of(
            "case", "default", "switch", "var", "let", "Int");

    private static List<String> separatorsList = List.of(
            "+", "-", "/", "*", "=", "(", ")", "{", "}", ":", ",", "...", "..<", "#", "$");

    private static List<String> specialRazdList = List.of("...", "..<");

    private static List<String> literals = new ArrayList<>();
    private static List<String> identifiers = new ArrayList<>();

    public static List<String> getIdentifiers() {
        return identifiers;
    }

    static List<Token> tokensTable = new ArrayList<>();
    private final List<String> lexemeTable = new ArrayList<>();
    public List<Token> getTokensTable() {
        return tokensTable;
    }
    private final int MAX_LENGTH = 12;


    private int globalCount;

    public void analyzer(List<String> inputFile) {
        tokensTable.clear();
        identifiers.clear();
        literals.clear();
        lexemeTable.clear();
        StringBuilder tmp = new StringBuilder("");
        for (String str : inputFile) {
            globalCount = 0;
            int position;
            while (globalCount < str.length()) {
                char currentSymbol = str.charAt(globalCount);
                tmp.delete(0, tmp.length());

                if (currentSymbol == ' ') {
                    globalCount++;
                    continue;
                }

                if (isCharacter(currentSymbol)) {
                    while (globalCount < str.length()) {
                        currentSymbol = str.charAt(globalCount);
                        if (isCharacter(currentSymbol) || isNumber(currentSymbol)) {
                            tmp.append(currentSymbol);
                            globalCount++;
                        } else {
                            break;
                        }
                    }

                    if (specialWord.containsKey(String.valueOf(tmp))) {
                        TokenType type = specialWord.get(String.valueOf(tmp));
                        lexemeTable.add(String.valueOf(tmp));

                        position = findID(specialWordsList, String.valueOf(tmp));
                        Token token = new Token(String.valueOf(tmp), position, type);
                        tokensTable.add(token);
                    } else  {
                        TokenType type = TokenType.IDENTIFIER;
                        if (tmp.length() > MAX_LENGTH) {
                            tmp.delete(MAX_LENGTH, tmp.length());
                            System.out.println("Идентификатор " + tmp + " был обрезан, т.к." +
                                    " он превышает 12 символов");
                        }

                        lexemeTable.add(String.valueOf(tmp));
                        if (!identifiers.contains(String.valueOf(tmp))) {
                            identifiers.add(String.valueOf(tmp));
                        }

                        position = findID(identifiers, String.valueOf(tmp));
                        Token token = new Token(String.valueOf(tmp), position,type);
                        tokensTable.add(token);

                    }

                } else if (isNumber(currentSymbol)) {
                    while (globalCount < str.length()) {
                        currentSymbol = str.charAt(globalCount);
                        if (isNumber(currentSymbol)) {
                            tmp.append(currentSymbol);
                            globalCount++;
                        } else {
                            break;
                        }
                    }


                    TokenType type = TokenType.LITERAL;
                    lexemeTable.add(String.valueOf(tmp));
                    if (!literals.contains(String.valueOf(tmp))) {
                        literals.add(String.valueOf(tmp));
                    }
                    position = findID(literals, String.valueOf(tmp));
                    Token token = new Token(String.valueOf(tmp), position, type);
                    tokensTable.add(token);
                }

                else if (separators.containsKey(currentSymbol)) {

                    TokenType type = separators.get(currentSymbol);
                    lexemeTable.add(String.valueOf(currentSymbol));

                    position = findID(separatorsList, String.valueOf(currentSymbol));
                    Token token = new Token(String.valueOf(currentSymbol), position, type);
                    tokensTable.add(token);
                    globalCount++;
                }

                else if (currentSymbol == '.') {
                    if (globalCount + 2 < str.length()) {
                        String range = str.substring(globalCount, globalCount + 3);
                        if (specialSymbols.containsKey(range)) {
                            TokenType type = specialSymbols.get(range);

                            lexemeTable.add(range);

                            position = findID(specialRazdList, range);

                            Token token = new Token(range,position,type);

                            tokensTable.add(token);
                            globalCount += 3;
                        } else {
                            lexemeTable.add(".");
                            tokensTable.add(new Token(".",-1,TokenType.ERROR));
                            globalCount++;
                        }
                    } else {
                        lexemeTable.add(".");
                        tokensTable.add(new Token(".",-1,TokenType.ERROR));
                        globalCount++;
                    }
                }

                else {
                    String errorSymbol = String.valueOf(currentSymbol);

                    lexemeTable.add(errorSymbol);

                    Token token = new Token(errorSymbol,-1,TokenType.ERROR);
                    tokensTable.add(token);
                    System.out.println("Неизвестный символ: " + errorSymbol);
                    globalCount++;
                }
            }
            lexemeTable.add("#");
            position = findID(separatorsList, "#");
            tokensTable.add(new Token("#", position, TokenType.HASH));
        }
        lexemeTable.add("$");
        int position = findID(separatorsList, "$");
        tokensTable.add(new Token("$", position, TokenType.EOF));
    }

    private boolean isCharacter(char symbol) {
        return Character.isLetter(symbol);
    }

    private boolean isNumber(char symbol) {
        return symbol >= '0' && symbol <= '9';
    }

    private int findID(List<String> current, String line) {
        for (int i = 0; i < current.size(); i++) {
            if (Objects.equals(current.get(i), line))
                return i;
        }
        return -1;
    }


    public List<String> getLexicalTable() {
        List<String> output = new ArrayList<>();
        for (int i = 0; i < lexemeTable.size(); i++) {
            String lexem = lexemeTable.get(i);
            output.add(String.format(
                    "%-3d %-5s ",
                    i + 1,
                    lexem
            ));
        }
        return output;
    }

    public List<String> getTokenTable() {
        List<String> output = new ArrayList<>();

        output.add(String.format("%-3s %-7s %-11s %-5s",
                "№", "Лексема", "Тип", "Индекс"));
        for (int i = 0; i < tokensTable.size(); i++) {
            Token token = tokensTable.get(i);


            output.add(String.format(
                    "%-3d %-7s %-11s %-5d",
                    i,
                    token.value,
                    token.token,
                    token.index
            ));
        }

        return output;
    }
}

