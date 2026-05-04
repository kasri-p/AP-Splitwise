package controllers;
/*
Explanation:
- This is a controller class for the login menu Controller.
- This class will be used to implement functions that do log in menu operations.
- notice that this class should not have any input and output and just use it to implement functionalities.
 */

import models.App;
import models.Result;
import models.User;
import models.enums.LoginMenuCommands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LoginMenuController {

    public Result login(String input) {
        Pattern pattern = Pattern.compile(LoginMenuCommands.Login.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String username = matcher.group(1);
        String password = matcher.group(2);

        User user = App.findUser(username);

        if (user == null) {
            return Result.failure("username doesn't exist!");
        }
        
        if (!password.equals(user.getPassword())) {
            return Result.failure("password is incorrect!");
        }

        // setting the user logged in to the current user
        App.setLoggedInUser(user);
        return Result.success("user logged in successfully.you are now in dashboard!");
    }

    // forgot password handling method
    public Result forgetPassword(String input) {
        Pattern pattern = Pattern.compile(LoginMenuCommands.ForgetPassword.getRegex());
        Matcher matcher = pattern.matcher(input);

        if (!matcher.find()) {
            return Result.failure("invalid command!");
        }

        String username = matcher.group(1);
        String email = matcher.group(2);

        User user = App.findUser(username);

        if (user == null) {
            return Result.failure("username doesn't exist!");
        }
        if (!email.equals(user.getEmail())) {
            return Result.failure("email doesn't match!");
        }

        // returning the value of password
        return Result.success("password : " + user.getPassword());
    }
}