package com.prm.fpt.view;

public interface SignupView {
    void showSignupSuccess(String message);
    void showSignupError(String error);
    void navigateToLogin();
}
