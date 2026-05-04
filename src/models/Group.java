package models;

import models.enums.GroupType;

import java.util.ArrayList;
import java.util.List;

public class Group {
    private int id;
    private String name;
    private GroupType type;
    private User creator;
    private List<User> members;
    private List<Expense> expenses;

    public Group(int id, String name, GroupType type, User creator) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.creator = creator;
        this.members = new ArrayList<>();
        this.expenses = new ArrayList<>();
        this.members.add(creator);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public GroupType getType() {
        return type;
    }

    public User getCreator() {
        return creator;
    }

    public List<User> getMembers() {
        return members;
    }

    public List<Expense> getExpenses() {
        return expenses;
    }


}
