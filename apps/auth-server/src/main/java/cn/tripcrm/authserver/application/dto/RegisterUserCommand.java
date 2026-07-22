package cn.tripcrm.authserver.application.dto;

/** Registration use-case input. */
public record RegisterUserCommand(String username, String email, String password) {}
