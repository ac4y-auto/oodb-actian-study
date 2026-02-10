package hu.study.actian.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Projekt domain modell - N:M kapcsolat a Person-nel.
 *
 * Az OODBMS-ben a many-to-many kapcsolat termeszetes:
 * - Person.projects -> List<Project>
 * - Project.members -> List<Person>
 * Nincs szukseg kapcsolo tablara (join table)!
 */
public class Project implements Serializable {

    private String name;
    private String description;
    private Date startDate;
    private Date endDate;
    private boolean active;
    private List<Person> members;

    public Project() {
        this.members = new ArrayList<>();
        this.active = true;
    }

    public Project(String name, String description) {
        this();
        this.name = name;
        this.description = description;
        this.startDate = new Date();
    }

    // --- Business Methods ---

    public void addMember(Person person) {
        if (members == null) {
            members = new ArrayList<>();
        }
        if (!members.contains(person)) {
            members.add(person);
        }
    }

    public void removeMember(Person person) {
        if (members != null) {
            members.remove(person);
        }
    }

    public void close() {
        this.active = false;
        this.endDate = new Date();
    }

    // --- Getters & Setters ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getStartDate() {
        return startDate;
    }

    public void setStartDate(Date startDate) {
        this.startDate = startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public void setEndDate(Date endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Person> getMembers() {
        return members;
    }

    public void setMembers(List<Person> members) {
        this.members = members;
    }

    @Override
    public String toString() {
        return "Project{name='" + name + "', active=" + active
                + ", members=" + (members != null ? members.size() : 0) + "}";
    }
}
