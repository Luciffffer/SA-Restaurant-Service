package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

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
    private String coverImageUrl;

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
            String coverImageUrl,
            String contactEmail,
            RestaurantType type,
            JpaAddressEmbeddable address
    ) {
        this.name = name;
        this.logoUrl = logoUrl;
        this.coverImageUrl = coverImageUrl;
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
                .setCoverImageUrl(this.coverImageUrl)
                .build();
    }

    public static JpaRestaurantInfoEmbeddable fromDomain(RestaurantInfo info) {
        return new JpaRestaurantInfoEmbeddable(
                info.name(),
                info.logoUrl(),
                info.coverImageUrl(),
                info.contactEmail(),
                info.type(),
                JpaAddressEmbeddable.fromDomain(info.address())
        );
    }

}
