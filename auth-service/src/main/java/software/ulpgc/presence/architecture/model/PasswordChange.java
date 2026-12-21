package software.ulpgc.presence.architecture.model;

public record PasswordChange(String currentPassword, String newPassword) {

    public boolean hasValidNewPassword() {
        return newPassword.length() >= AccountRequest.minPasswordLength;
    }
}
