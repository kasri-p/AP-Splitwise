package controllers;

import models.App;
import models.Result;
import models.User;
import models.enums.SignUpMenuCommands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SignUpMenuController {

    public Result register(String input) {
        // Use regex to extract all registration parameters at once
        Pattern pattern = Pattern.compile(SignUpMenuCommands.Register.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        // Extract parameters from regex groups
        String username = matcher.group(1);
        String password = matcher.group(2);
        String email = matcher.group(3);
        String name = matcher.group(4);

        // Checking if the username format is valid
        if (!isUsernameValid(username)) {
            return Result.failure("username format is invalid!");
        }

        // Checking if the username is taken
        if (App.isUsernameTaken(username)) {
            return Result.failure("this username is already taken!");
        }

        // Validating the password
        if (!isPasswordValid(password)) {
            return Result.failure("password format is invalid!");
        }

        // Validating the email
        if (!isEmailValid(email)) {
            return Result.failure("email format is invalid!");
        }

        // Validating the name
        if (!isNameValid(name)) {
            return Result.failure("name format is invalid!");
        }

        // Creating the new user
        User newUser = new User(username, password, email, name);
        App.registerUser(newUser);
        String message = "user registered successfully.you are now in login menu!";

        return Result.success(message);
    }

    // Validation of registering options
    private boolean isUsernameValid(String username) {
        return username.matches("");
    }

    private boolean isPasswordValid(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)" +
                "(?=.*[!@#$%^&*])[a-zA-Z\\d!@#$%^&*]{6,12}$";
        return password.matches(regex);
    }

    private boolean isEmailValid(String email) {
        String regex = "^[a-zA-Z][a-zA-Z0-9-_.]{3,9}@[a-z]{1}" +
                "[a-z-.]{1,5}[a-z]{1}\\.(org|com|net|edu)$";
        return email.matches(regex);
    }

    private boolean isNameValid(String name) {
        return name.matches("^[a-zA-Z-]+$") &&
                !name.startsWith("-") && !name.endsWith("-");
    }
}