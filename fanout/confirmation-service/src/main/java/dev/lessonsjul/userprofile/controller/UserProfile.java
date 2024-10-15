package dev.lessonsjul.userprofile.controller;

public record UserProfile(
        String accountId,
        String name,
        String username,
        String surname,
        String email
) {
}