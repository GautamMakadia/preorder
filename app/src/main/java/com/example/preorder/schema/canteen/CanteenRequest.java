package com.example.preorder.schema.canteen;

public class CanteenRequest {
    private String name;

    public CanteenRequest() {}

    public CanteenRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
