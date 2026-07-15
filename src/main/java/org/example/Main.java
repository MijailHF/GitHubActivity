package org.example;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Please insert a username");
            return;
        }
        try {
            ActivityManager.showActivities(args[0],args[1]);
        } catch (IndexOutOfBoundsException e) {
            ActivityManager.showActivities(args[0],"all");
        }
    }
}