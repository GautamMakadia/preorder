package com.example.preorder.schema.item;

public class SubItemTypeResponse {
    private Long id;
    private String name;
    private Integer extraPrice;
    private Long itemId;

    public SubItemTypeResponse() {}

    public SubItemTypeResponse(Long id, String name, Integer extraPrice, Long itemId) {
        this.id = id;
        this.name = name;
        this.extraPrice = extraPrice;
        this.itemId = itemId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }
}
