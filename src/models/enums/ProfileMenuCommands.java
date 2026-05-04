package models.enums;
/*
Explanation:
- we have commands in our profile menu and this commands need regexes to be checked.
- put those regexes here and use them in your code.
- this regexes need some functions, put those functions in here.
 */

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public enum ProfileMenuCommands implements Command {
    ShowUserInfo("^\\s*show\\s+user\\s+info\\s*$"),
    ChangeCurrency("^\\s*change-currency\\s+-n\\s+(.*)\\s*$"),
    ChangeUsername("^\\s*change-username\\s+-n\\s+(.*)\\s*$"),
    ChangePassword("^\\s*change-password\\s+-o\\s+(.*)\\s+-n\\s+(\\S+)\\s*$"),
    Back("^\\s*back\\s*$"),
    Exit("^\\s*exit\\s*$");

    private final String regex;

    ProfileMenuCommands(String regex) {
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
