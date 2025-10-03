package model;

public class CustomerOrder {

    int id;
    String description;

    public CustomerOrder(int id, String description) {
        this.id = id;
        this.description = description;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "CustomerOrder{" +
                "id=" + id +
                ", description='" + description + '\'' +
                '}';
    }
}
