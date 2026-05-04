package controllers;
/*
Explanation:
- This is a controller class for the profile menu Controller.
- This class will be used to implement functions that do profile menu operations.
- notice that this class should not have any input and output and just use it to implement functionalities.
 */

import jdk.jfr.consumer.RecordedFrame;
import models.App;
import models.Result;
import models.User;
import models.enums.Currency;
import models.enums.ProfileMenuCommands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ProfileMenuController {

    public Result changeCurrency(String input) {
        Pattern pattern = Pattern.compile(ProfileMenuCommands.ChangeCurrency.getRegex());
        Matcher matcher = pattern.matcher(input);
        if (!matcher.matches()) {
            return Result.failure("invalid command!");
        }

        String newCurrency = matcher.group(1);

        // Validating currency format
        try {
            Currency currency = Currency.valueOf(newCurrency);
            User user = App.getLoggedInUser();
            user.setCurrency(currency);
            return Result.success("your currency changed to " + newCurrency + " successfully!");
        } catch (IllegalArgumentException e) {
            return Result.failure("currency format is invalid!");
        }
    }

    public Result changeUsername(String input) {
        Pattern pattern = Pattern.compile(ProfileMenuCommands.ChangeUsername.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.matches()) {
            return Result.failure("invalid command!");
        }

        String newUsername = matcher.group(1);
        User user = App.getLoggedInUser();

        // Checking if the username is same as the old one
        if (user.getUsername().equals(newUsername)) {
            return Result.failure("please enter a new username!");
        }

        // Checking if the username is taken
        if (App.isUsernameTaken(newUsername)) {
            return Result.failure("this username is already taken!");
        }

        // Validating the name
        if (!isUsernameValid(newUsername)) {
            return Result.failure("new username format is invalid!");
        }

        // Changing the username
        user.setUsername(newUsername);
        return Result.success("your username changed to " + newUsername + " successfully!");
    }

    public Result changePassword(String input) {
        Pattern pattern = Pattern.compile(ProfileMenuCommands.ChangePassword.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.matches()) {
            return Result.failure("invalid command!");
        }


        String oldPassword = matcher.group(1);
        String newPassword = matcher.group(2);

        User user = App.getLoggedInUser();

        // Checking if the given password matches the user's password
        if (!user.getPassword().equals(oldPassword)) {
            return Result.failure("password incorrect!");
        }

        // Checking if the new password is the same as old one
        if (user.getPassword().equals(newPassword)) {
            return Result.failure("please enter a new password!");
        }

        // Validating new password
        if (!isPasswordValid(newPassword)) {
            return Result.failure("new password format is invalid!");
        }

        // Setting the new password for the user
        user.setPassword(newPassword);
        return Result.success("your password changed successfully!");
    }

    private boolean isUsernameValid(String username) {
        return username.matches("^[a-zA-Z][a-zA-Z0-9-_.]{3,9}$");
    }

    private boolean isPasswordValid(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)" +
                "(?=.*[!@#$%^&*])[a-zA-Z\\d!@#$%^&*]{6,12}$";
        return password.matches(regex);
    }
}
