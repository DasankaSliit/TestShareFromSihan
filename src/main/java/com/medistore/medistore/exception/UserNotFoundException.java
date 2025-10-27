package com.medistore.medistore.exception;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(Long id) { super("User not found: " + id); }
    public UserNotFoundException(String login) { super("User not found: " + login); }
}
