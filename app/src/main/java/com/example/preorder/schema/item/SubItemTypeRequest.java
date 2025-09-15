package com.example.preorder.schema.item;

public class SubItemTypeRequest {
    private String name;
    private Integer extraPrice;

    public SubItemTypeRequest() {}

    public SubItemTypeRequest(String name, Integer extraPrice) {
        this.name = name;
        this.extraPrice = extraPrice;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getExtraPrice() {
        return extraPrice;
    }

    public void setExtraPrice(Integer extraPrice) {
        this.extraPrice = extraPrice;
    }
}
