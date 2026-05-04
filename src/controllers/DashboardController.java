package controllers;

import models.App;
import models.Expense;
import models.Group;
import models.Result;
import models.User;
import models.enums.Currency;
import models.enums.DashboardCommands;
import models.enums.GroupType;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashboardController {

    // Create a new group
    public Result createGroup(String input) {
        Pattern pattern = Pattern.compile(DashboardCommands.CreateGroup.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String name = matcher.group(1).trim();
        String typeStr = matcher.group(2);

        if (!isGroupNameValid(name)) {
            return Result.failure("group name format is invalid!");
        }

        GroupType type;
        try {
            if (typeStr.equals("Zan-o-Bache")) {
                type = GroupType.ZAN_O_BACHE;
            } else {
                type = GroupType.valueOf(typeStr.toUpperCase());
            }
        } catch (IllegalArgumentException e) {
            return Result.failure("group type is invalid!");
        }

        // creating the new group
        int id = App.getNextGroupId();
        User creator = App.getLoggedInUser();
        Group newGroup = new Group(id, name, type, creator);

        // adding the group for app and user
        App.addGroup(newGroup);
        creator.addGroup(newGroup);

        return Result.success("group created successfully!");
    }

    public List<Group> getUserGroups() {
        return App.getLoggedInUser().getGroups();
    }

    public Result addUserToGroup(String input) {
        Pattern pattern = Pattern.compile(DashboardCommands.AddUser.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String username = matcher.group(1);
        String email = matcher.group(2);

        // checking if user exists
        User userToAdd = App.findUser(username);
        if (userToAdd == null) {
            return Result.failure("user not found!");
        }

        int groupId;

        if (!checkId(matcher.group(3))) {
            return Result.failure("group not found!");
        }

        try {
            groupId = Integer.parseInt(matcher.group(3));
        } catch (NumberFormatException e) {
            return Result.failure("group not found!");
        }

        // checking if group exists
        Group group = App.findGroupById(groupId);
        if (group == null) {
            return Result.failure("group not found!");
        }

        // checking if user is already in the group
        if (group.getMembers().contains(userToAdd)) {
            return Result.failure("user already in the group!");
        }

        // checking if email matches the username
        if (!userToAdd.getEmail().equals(email)) {
            return Result.failure("the email provided does not match the username!");
        }

        // checking if user is the creator of the group
        User loggedInUser = App.getLoggedInUser();
        if (!group.getCreator().equals(loggedInUser)) {
            return Result.failure("only the group creator can add users!");
        }


        // adding the user to group
        group.getMembers().add(userToAdd);
        userToAdd.addGroup(group);

        return Result.success("user added to the group successfully!");
    }

    // adding a new expense
    public Result addExpense(String input, List<String> userDetails) {
        Pattern pattern = Pattern.compile(DashboardCommands.AddExpense.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        int groupId;
        String sharingType;
        sharingType = matcher.group(2).trim();
        int totalExpense = 0;
        int numberOfUsers;
        boolean expenseWrong = false;
        numberOfUsers = Integer.parseInt(matcher.group(4).trim());

        try {
            groupId = Integer.parseInt(matcher.group(1).trim());

        } catch (NumberFormatException e) {
            return Result.failure("group not found!");
        }

        try {
            totalExpense = Integer.parseInt(matcher.group(3).trim());
            // Validate expense format
//            if (!isExpenseFormatValid(String.valueOf(totalExpense))) {
//                expenseWrong = true;
//            }
        } catch (NumberFormatException e) {
            expenseWrong = true;
//            System.out.println("radikal");
        }


        // Check if group exists
        Group group = App.findGroupById(groupId);
        if (group == null || !checkId(matcher.group(1))) {
            return Result.failure("group not found!");
        }

        // Get logged-in user (the one paying the expense)
        User payer = App.getLoggedInUser();

        // Parse user details
        if (userDetails.size() != numberOfUsers) {
            return Result.failure("invalid number of users!");
        }

        // Initialize a list to collect missing users or users not in group
        List<String> invalidUsers = new ArrayList<>();

        Map<User, Integer> userExpenses = new HashMap<>();
        int totalCalculatedExpense = 0;

        if (sharingType.equals("equally")) {
            // For equally sharing
            int share = totalExpense / numberOfUsers;

            // First check all users exist and are in the group
            for (String username : userDetails) {
                User user = App.findUser(username);
                if (user == null) {
                    invalidUsers.add(username + " not in group!");
                    continue;
                }

                if (!group.getMembers().contains(user)) {
                    invalidUsers.add(username + " not in group!");
                    continue;
                }

                userExpenses.put(user, share);
                totalCalculatedExpense += share;
            }

            // If any users are invalid, return all at once
            if (!invalidUsers.isEmpty()) {
                return Result.failure(String.join("\n", invalidUsers));
            } else if (expenseWrong) {
//                System.out.println("radikal");
                return Result.failure("expense format is invalid!");
            }

            // Handle rounding error by giving the remainder to the first user
            if (totalCalculatedExpense != totalExpense) {
                User firstUser = App.findUser(userDetails.get(0));
                int newShare = userExpenses.get(firstUser) + (totalExpense - totalCalculatedExpense);
                userExpenses.put(firstUser, newShare);
            }
        } else if (sharingType.equals("unequally")) {
            // For unequally sharing
            for (String userDetail : userDetails) {
                Pattern userDetailsPattern = Pattern.compile("^\\s*(\\S+-?)\\s+(.*)\\s*$");
                Matcher userDatailsMatcher = userDetailsPattern.matcher(userDetail);

                userDatailsMatcher.matches();

                String username = userDatailsMatcher.group(1);
                int expense;


                User user = App.findUser(username);
                if (user == null) {
                    invalidUsers.add(username + " not in group!");
                    continue;
                }

                if (!group.getMembers().contains(user)) {
                    invalidUsers.add(username + " not in group!");
                    continue;
                }

                if (!isExpenseFormatValid(userDatailsMatcher.group(2))) {
                    expenseWrong = true;
//                    System.out.println("man injam" + userDatailsMatcher.group(2));
                    continue;
                }

                try {
                    expense = Integer.parseInt(userDatailsMatcher.group(2));
                } catch (NumberFormatException e) {
                    expenseWrong = true;
                    System.out.println("radikal");
                    continue;
                }

                userExpenses.put(user, expense);
                totalCalculatedExpense += expense;
            }


            // If any users are invalid, return all at once
            if (!invalidUsers.isEmpty()) {
                return Result.failure(String.join("\n", invalidUsers));
            } else if (expenseWrong) {
//                System.out.println("radikal");
                return Result.failure("expense format is invalid!");
            }

            // Check if total matches
            if (totalCalculatedExpense != totalExpense) {
                return Result.failure("the sum of individual costs does not equal the total cost!");
            }
        }

        userExpenses.remove(payer);

        if (userExpenses.isEmpty() && !sharingType.equals("unequally")) {
            return Result.success("expense added successfully!");
        }

        // Creating and adding the expense to the group
        Expense expense = new Expense(payer, userExpenses, payer.getCurrency());
        group.getExpenses().add(expense);


        return Result.success("expense added successfully!");
    }

    public Result showBalance(String input) {
        Pattern pattern = Pattern.compile(DashboardCommands.ShowBalance.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String username = matcher.group(1);

        // Checking if user exists
        User otherUser = App.findUser(username);
        if (otherUser == null) {
            return Result.failure("user not found!");
        }

        User currentUser = App.getLoggedInUser();
        Currency currentUserCurrency = currentUser.getCurrency();

        // Getting all common groups
        List<Group> commonGroups = getCommonGroups(currentUser, otherUser);
        List<String> commonGroupNames = new ArrayList<>();
        for (Group group : commonGroups) {
            commonGroupNames.add(group.getName());
        }

        int balance = calculateBalance(currentUser, otherUser);

        if (balance == 0) {
            return Result.success("you are settled with " + otherUser.getUsername());
        } else if (balance > 0) {
            return Result.success(otherUser.getUsername() + " owes you " + balance + " " + currentUserCurrency.getName() + " in " + formatGroupNames(commonGroupNames) + "!");
        } else {
            return Result.success("you owe " + otherUser.getUsername() + " " + Math.abs(balance) + " " + currentUserCurrency.getName() + " in " + formatGroupNames(commonGroupNames) + "!");
        }
    }

    public Result settleUp(String input) {
        Pattern pattern = Pattern.compile(DashboardCommands.SettleUp.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String username = matcher.group(1);
        String moneyStr = matcher.group(2);

        // Checking if user exists
        User otherUser = App.findUser(username);
        if (otherUser == null) {
            return Result.failure("user not found!");
        }

        // Validating money format
        int money = 0;
        try {
            money = Integer.parseInt(moneyStr);
        } catch (NumberFormatException e) {
            return Result.failure("input money format is invalid!");
        }

        User currentUser = App.getLoggedInUser();
        Currency currentUserCurrency = currentUser.getCurrency();

        // Getting common groups sorted by ID
        List<Group> commonGroups = getCommonGroups(currentUser, otherUser);
        commonGroups.sort(Comparator.comparingInt(Group::getId));

        if (commonGroups.isEmpty()) {
            return Result.success("you are settled with " + otherUser.getUsername() + " now!");
        }

        // Calculating balances for each group
        Map<Integer, Integer> groupBalances = new HashMap<>();
        for (Group group : commonGroups) {
            int balance = calculateBalanceInGroup(currentUser, otherUser, group);
            if (balance != 0) {
                groupBalances.put(group.getId(), balance);
            }
        }

        // Processing settlement starting from the lowest group ID
        int remainingMoney = money;
        Map<Integer, Integer> newBalances = new HashMap<>(groupBalances);

        for (Group group : commonGroups) {
            int groupId = group.getId();
            int balance = groupBalances.getOrDefault(groupId, 0);

            if (balance < 0) {
                int amountToSettle = Math.min(Math.abs(balance), remainingMoney);
                newBalances.put(groupId, balance + amountToSettle);
                remainingMoney -= amountToSettle;

                if (remainingMoney == 0) {
                    break;
                }
            }
        }

        // If there's still money left, it becomes a credit in the last common group
        if (remainingMoney > 0) {
            Group lastGroup = commonGroups.get(commonGroups.size() - 1);
            int lastGroupId = lastGroup.getId();
            int lastGroupBalance = newBalances.getOrDefault(lastGroupId, 0);
            newBalances.put(lastGroupId, lastGroupBalance + remainingMoney);
        }

        User originalCurrentUser = currentUser;
        User originalOtherUser = otherUser;

        // Apply the new balances
        for (Group group : commonGroups) {
            int groupId = group.getId();

            if (newBalances.containsKey(groupId) && (!groupBalances.containsKey(groupId) || !Objects.equals(newBalances.get(groupId), groupBalances.get(groupId)))) {

                // removing all expenses between these two users in this group (dahanemoon service shod bekhoda)
                group.getExpenses().removeIf(expense ->
                        (expense.getPayer().equals(originalCurrentUser) && expense.getUserExpenses().containsKey(originalOtherUser)) ||
                                (expense.getPayer().equals(originalOtherUser) && expense.getUserExpenses().containsKey(originalCurrentUser))
                );

                int newBalance = newBalances.get(groupId);
                if (newBalance != 0) {
                    Map<User, Integer> userExpenses = new HashMap<>();

                    if (newBalance > 0) {
                        // the other user owes us
                        userExpenses.put(otherUser, newBalance);
                        group.getExpenses().add(new Expense(currentUser, userExpenses, currentUserCurrency));
                    } else {
                        // we the other user
                        userExpenses.put(currentUser, Math.abs(newBalance));
                        group.getExpenses().add(new Expense(otherUser, userExpenses, currentUserCurrency));
                    }
                }
            }
        }

        int finalBalance = calculateBalance(currentUser, otherUser);

        if (finalBalance == 0) {
            return Result.success("you are settled with " + otherUser.getUsername() + " now!");
        } else if (finalBalance > 0) {
            return Result.success(otherUser.getUsername() + " owes you " + finalBalance + " " + currentUserCurrency.getName() + " now!");
        } else {
            return Result.success("you owe " + otherUser.getUsername() + " " + Math.abs(finalBalance) + " " + currentUserCurrency.getName() + " now!");
        }
    }

    // Validate group name format
    private boolean isGroupNameValid(String name) {
        return name.matches("[a-zA-Z0-9!@#$%^&* ]{4,30}");
    }

    // Validate expense format
    private boolean isExpenseFormatValid(String expense) {
        return expense.matches("^[0-9]+$");
    }

    // Get common groups between two users
    private List<Group> getCommonGroups(User user1, User user2) {
        List<Group> commonGroups = new ArrayList<>();
        for (Group group : user1.getGroups()) {
            if (group.getMembers().contains(user2)) {
                commonGroups.add(group);
            }
        }
        return commonGroups;
    }

    private int calculateBalanceInGroup(User user1, User user2, Group group) {
        int balance = 0;
        Currency user1Currency = user1.getCurrency();

        for (Expense expense : group.getExpenses()) {
            if (expense.getPayer().equals(user1)) {
                int amountOwed = expense.getAmountUserOwes(user2);
                if (amountOwed > 0) {
                    if (expense.getCurrency() != user1Currency) {
                        amountOwed = expense.convertAmount(amountOwed, user1Currency);
                    }
                    balance += amountOwed;
                }
            } else if (expense.getPayer().equals(user2)) {
                int amountOwed = expense.getAmountUserOwes(user1);
                if (amountOwed > 0) {
                    if (expense.getCurrency() != user1Currency) {
                        amountOwed = expense.convertAmount(amountOwed, user1Currency);
                    }
                    balance -= amountOwed;
                }
            }
        }

        return balance;
    }

    private int calculateBalance(User user1, User user2) {
        int balance = 0;

        for (Group group : getCommonGroups(user1, user2)) {
            balance += calculateBalanceInGroup(user1, user2, group);
        }

        return balance;
    }

    private String formatGroupNames(List<String> groupNames) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < groupNames.size(); i++) {
            result.append(groupNames.get(i));
            if (i < groupNames.size() - 1) {
                result.append(", ");
            }
        }
        return result.toString();
    }

    private boolean checkId(String idStr) {
        if (idStr == null || idStr.isEmpty()) {
            return false;
        }

        if (!idStr.matches("\\d+")) {
            return false;
        }

        try {
            int id = Integer.parseInt(idStr);
            return id > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}