package entity;

/**
 * Thực thể Món ăn / Bia / Đồ uống trong thực đơn.
 */
public class MenuItem {
    private final String itemId;
    private String name;
    private MenuCategory category;
    private Station station;
    private long price;
    private boolean available;
    private int prepTimeMinutes;
    private boolean special;
    private String description;

    public MenuItem(
        String itemId,
        String name,
        MenuCategory category,
        Station station,
        long price,
        boolean available,
        int prepTimeMinutes,
        boolean special,
        String description
    ) {
        this.itemId = itemId;
        this.name = name;
        this.category = category;
        this.station = station;
        this.price = price;
        this.available = available;
        this.prepTimeMinutes = prepTimeMinutes;
        this.special = special;
        this.description = description == null ? "" : description;
    }

    public String getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public MenuCategory getCategory() {
        return category;
    }

    public Station getStation() {
        return station;
    }

    public long getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public int getPrepTimeMinutes() {
        return prepTimeMinutes;
    }

    public boolean isSpecial() {
        return special;
    }

    public String getDescription() {
        return description;
    }

    public void setPrice(long price) {
        this.price = price;
    }
}
