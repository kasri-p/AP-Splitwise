package models.enums;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/*
Explanation:
- We need to define commands for dashboard operations.
- These commands need regexes to be checked.
- Put those regexes here and use them in your code.
 */

public enum DashboardCommands implements Command {
    CreateGroup("^\\s*create-group\\s+-n\\s+(.*)\\s+-t\\s+(\\S+)\\s*$"),
    ShowMyGroups("^\\s*show\\s+my\\s+groups\\s*$"),
    AddUser("^\\s*add-user\\s+-u\\s+(\\S+)\\s+-e\\s+(\\S+)\\s+-g\\s+(\\S+)\\s*$"),
    AddExpense("^\\s*add-expense\\s+-g\\s+(\\S+)\\s+-s\\s+(equally|unequally)\\s+-t\\s+(.+?)\\s+-n\\s+(\\d+)\\s*$"),
    ShowBalance("^\\s*show\\s+balance\\s+-u\\s+(.*)\\s*$"),
    SettleUp("^\\s*settle-up\\s+-u\\s+(\\S+)\\s+-m\\s+(\\S+)\\s*$"),
    GoToProfileMenu("^\\s*go\\s+to\\s+profile\\s+menu$"),
    Logout("^\\s*logout\\s*$"),
    Exit("^\\s*exit\\s*$");

    private final String regex;

    DashboardCommands(String regex) {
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