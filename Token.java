public class Token {
    public String value;
    public int index;
    public TokenType token;

    public Token(String value, int index,TokenType token) {
        this.value = value;
        this.index = index;
        this.token = token;
    }

}