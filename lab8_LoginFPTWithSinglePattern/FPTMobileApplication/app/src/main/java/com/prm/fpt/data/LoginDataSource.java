package com.prm.fpt.data;

import com.prm.fpt.data.model.LoggedInUser;

import java.io.IOException;

public class LoginDataSource {

    public Result<com.prm.fpt.data.model.LoggedInUser> login(String username, String password) {
        try{
            LoggedInUser fakeUser =
                    new LoggedInUser(
                            java.util.UUID.randomUUID().toString(),
                    "KhoiPM FPT");
            return new Result.Success<>(fakeUser);
        } catch (Exception e){
            return new Result.Error(new IOException("Login failed", e));
        }
    }

    public void logout() {

    }
}
