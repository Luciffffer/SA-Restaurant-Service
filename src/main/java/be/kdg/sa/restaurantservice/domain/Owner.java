package be.kdg.sa.restaurantservice.domain;

public class Owner {

    private long id;

    private String firstName;
    private String lastName;
    private String email;

    private Restaurant restaurant;

    public void addRestaurant(Restaurant restaurant) {
        if (this.restaurant != null) {
            throw new IllegalStateException("Owner already has a restaurant");
        }
        this.restaurant = restaurant;
    }

}
