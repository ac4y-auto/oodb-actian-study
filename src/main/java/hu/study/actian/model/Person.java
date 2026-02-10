package hu.study.actian.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Szemely domain modell - fo entitas az OODBMS pilot-ban.
 *
 * Kulonbseg az ORM-hez kepest:
 * - Nincs @Entity, @Table, @Column annotacio
 * - A komplex tipusok (Address, List<Project>) nativan tarolodnak
 * - Az objektum grafot az adatbazis kozvetlenul kezeli
 * - Nincs szukseg JOIN-okra a navigaciohoz
 */
public class Person implements Serializable {

    private String name;
    private int age;
    private String email;
    private Address address;
    private List<Project> projects;

    public Person() {
        this.projects = new ArrayList<>();
    }

    public Person(String name, int age) {
        this();
        this.name = name;
        this.age = age;
    }

    public Person(String name, int age, String email, Address address) {
        this(name, age);
        this.email = email;
        this.address = address;
    }

    // --- Business Methods ---

    public void addProject(Project project) {
        if (projects == null) {
            projects = new ArrayList<>();
        }
        projects.add(project);
        project.addMember(this);
    }

    public void removeProject(Project project) {
        if (projects != null) {
            projects.remove(project);
            project.removeMember(this);
        }
    }

    // --- Getters & Setters ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public List<Project> getProjects() {
        return projects;
    }

    public void setProjects(List<Project> projects) {
        this.projects = projects;
    }

    @Override
    public String toString() {
        return "Person{name='" + name + "', age=" + age + ", email='" + email + "'"
                + (address != null ? ", address=" + address : "")
                + ", projects=" + (projects != null ? projects.size() : 0) + "}";
    }
}
