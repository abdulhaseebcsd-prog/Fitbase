package com.example.fitbase;


public class ChatMessage {
    private String message;
    private boolean isUser;

    //this is the constructor for the ChatMessage class and this is used to set the message and the user
    public ChatMessage(String message, boolean isUser) {
        this.message = message;
        this.isUser = isUser;
    }
//this is the getter for the ChatMessage and this is used to get the message
    public String getMessage() {
        return message;
    }
//this is the getter for the ChatMessage and this is used to get the user
    public boolean isUser() {
        return isUser;
    }
}
