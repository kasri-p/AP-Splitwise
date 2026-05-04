package models.enums;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public enum SignUpMenuCommands implements Command {
    Register("^\\s*register\\s+-u\\s+(.*)\\s+-p\\s+(.*)\\s+-e\\s+(.*)\\s+-n\\s+(.*)\\s*$"),
    GoToLogin("^\\s*go\\s+to\\s+login\\s+menu\\s*$"),
    Exit("^\\s*exit\\s*$");

    private final String regex;

    SignUpMenuCommands(String regex) {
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
