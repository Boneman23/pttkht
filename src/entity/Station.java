package entity;

/**
 * Bộ phận tiếp nhận và chế biến món (Bếp hoặc Quầy bia/đồ uống).
 */
public enum Station {
    BEP("Bếp"),
    QUAY("Quầy bia / Đồ uống");

    private final String displayName;

    Station(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
