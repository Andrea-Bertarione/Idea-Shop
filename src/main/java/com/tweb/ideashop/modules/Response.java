package com.tweb.ideashop.modules;

import com.tweb.ideashop.data.ErrorData;
import com.tweb.ideashop.enums.Status;

import java.util.HashMap;

public class Response {
    private HashMap<String, Object> data;
    private Status status;

    public Response(Status status) {
        this.data = new HashMap<String, Object>();
        this.status = status;
    }

    public Object getData() {
        return data;
    }
    public void addData(String name, Object data) {
        this.data.put(name, data);
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
        this.data = null;

        if (status == Status.ERROR) {
            setupErrorStatus();
        }
    }

    private void setupErrorStatus(){
        this.addData("errorData", new ErrorData(ErrorData.DefaultErrorMessage, false,  null));
    }
}
