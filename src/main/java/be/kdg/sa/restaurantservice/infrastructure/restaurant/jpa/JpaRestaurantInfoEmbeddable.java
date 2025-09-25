package be.kdg.sa.restaurantservice.infrastructure.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.Address;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantInfo;
import be.kdg.sa.restaurantservice.domain.restaurant.RestaurantType;
import jakarta.persistence.*;

@Embeddable
public class JpaRestaurantInfoEmbeddable {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String logoUrl;

    @Column(nullable = false)
    private String contactEmail;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RestaurantType type;

    @Embedded
    private JpaAddressEmbeddable address;

    protected JpaRestaurantInfoEmbeddable() {} // For JPA

    public JpaRestaurantInfoEmbeddable(
            String name,
            String logoUrl,
            String contactEmail,
            RestaurantType type,
            JpaAddressEmbeddable address
    ) {
        this.name = name;
        this.logoUrl = logoUrl;
        this.contactEmail = contactEmail;
        this.type = type;
        this.address = address;
    }

    public RestaurantInfo toDomain() {
        return new RestaurantInfo.Builder()
                .setName(this.name)
                .setLogoUrl(this.logoUrl)
                .setContactEmail(this.contactEmail)
                .setType(this.type)
                .setAddress(this.address.toDomain())
                .build();
    }

    public static JpaRestaurantInfoEmbeddable fromDomain(RestaurantInfo info) {
        return new JpaRestaurantInfoEmbeddable(
                info.name(),
                info.logoUrl(),
                info.contactEmail(),
                info.type(),
                JpaAddressEmbeddable.fromDomain(info.address())
        );
    }

}
