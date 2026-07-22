package cn.tripcrm.authserver.application.dto;

/** Public representation of a newly registered account. */
public record RegisteredUserView(Long id, String username, String email) {}
