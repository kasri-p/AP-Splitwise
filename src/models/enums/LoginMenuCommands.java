package models.enums;

import java.util.regex.*;

/*
Explanation:
- we have commands in our login menu and this commands need regexes to be checked.
- put those regexes here and use them in your code.
- this regexes need some functions, put those functions in here.
 */

public enum LoginMenuCommands implements Command {
    Login("^\\s*login\\s+-u\\s+(\\S+)\\s+-p\\s+(\\S+)\\s*$"),
    ForgetPassword("^\\s*forget-password\\s+-u\\s+(\\S+)\\s+-e\\s+(\\S+)\\s*$"),
    GoToSignUp("^\\s*go\\s+to\\s+signup\\s+menu\\s*$"),
    Exit("^\\s*exit\\s*$");

    private final String regex;

    LoginMenuCommands(String regex) {
        this.regex = regex;
    }

    @Override
    public String getRegex() {
        return regex;
    }

    @Override
    public boolean matches(String input) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(input);
        return matcher.matches();
    }
}