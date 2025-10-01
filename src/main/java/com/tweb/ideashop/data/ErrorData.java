package com.tweb.ideashop.data;

public class ErrorData {
    public static String DefaultErrorMessage = "Internal Server Error";
    private String message;
    private boolean redirect;
    private String location;

    public ErrorData(String message, boolean redirect, String location) {
        this.message = message;
        this.redirect = redirect;
        this.location = location;
    }

    public boolean isRedirect() {
        return redirect;
    }

    public void setRedirect(boolean redirect) {
        this.redirect = redirect;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
}
