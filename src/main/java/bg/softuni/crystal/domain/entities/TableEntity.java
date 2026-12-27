package bg.softuni.crystal.domain.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "tables")
public class TableEntity extends BaseEntity{

    @NotNull
    private int capacity;
    private String name;
    private boolean smokingAllowed;

    public TableEntity() {
    }

    public int getCapacity() {
        return capacity;
    }

    public TableEntity setCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public String getName() {
        return name;
    }

    public TableEntity setName(String name) {
        this.name = name;
        return this;
    }

    public boolean isSmokingAllowed() {
        return smokingAllowed;
    }

    public TableEntity setSmokingAllowed(boolean smokingAllowed) {
        this.smokingAllowed = smokingAllowed;
        return this;
    }
}
