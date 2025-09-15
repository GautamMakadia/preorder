package com.example.preorder.schema.category;

public class CategoryRequest {
    private String name;
    private Long canteenId;
    private String imageUrl;

    public CategoryRequest() {}

    public CategoryRequest(String name, Long canteenId, String imageUrl) {
        this.name = name;
        this.canteenId = canteenId;
        this.imageUrl = imageUrl;
    }

    public Long getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Long canteenId) {
        this.canteenId = canteenId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
