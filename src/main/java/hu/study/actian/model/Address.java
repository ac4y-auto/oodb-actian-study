package hu.study.actian.model;

import java.io.Serializable;

/**
 * Cim domain modell - beagyazott (embedded) ertek objektum.
 *
 * Az Actian NoSQL-ben ez az objektum a Person reszekent tarolodik,
 * nincs szukseg kulon tablara vagy mapping-re.
 */
public class Address implements Serializable {

    private String street;
    private String city;
    private String zipCode;
    private String country;

    public Address() {
    }

    public Address(String street, String city, String zipCode, String country) {
        this.street = street;
        this.city = city;
        this.zipCode = zipCode;
        this.country = country;
    }

    // --- Getters & Setters ---

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public String toString() {
        return street + ", " + zipCode + " " + city + ", " + country;
    }
}
