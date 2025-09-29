package be.kdg.sa.restaurantservice.infrastructure.persistence.restaurant.jpa;

import be.kdg.sa.restaurantservice.domain.restaurant.Address;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAddressEmbeddable {

    @Column(nullable = false)
    private String street;

    @Column(nullable = false)
    private String number;

    @Column(nullable = false)
    private String city;

    @Column(nullable = false)
    private String postalCode;

    @Column(nullable = false)
    private String country;

    protected JpaAddressEmbeddable() {} // For JPA

    public JpaAddressEmbeddable(
            String street,
            String number,
            String city,
            String postalCode,
            String country
    ) {
        this.street = street;
        this.number = number;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public Address toDomain() {
        return new Address(
                this.street,
                this.number,
                this.city,
                this.postalCode,
                this.country
        );
    }

    public static JpaAddressEmbeddable fromDomain(Address address) {
        return new JpaAddressEmbeddable(
                address.street(),
                address.number(),
                address.city(),
                address.postalCode(),
                address.country()
        );
    }

}
