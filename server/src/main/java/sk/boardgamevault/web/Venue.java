package sk.boardgamevault.web;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Venue {
    @Id
    private Integer id;
    private String name;
    private String address;
    private String city;

    protected Venue() {
    }

    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
}
