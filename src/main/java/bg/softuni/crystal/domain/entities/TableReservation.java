package bg.softuni.crystal.domain.entities;

import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.LinkedHashSet;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "table_reservations")
public class TableReservation extends BaseEntity {

    @NotNull
    private LocalDate reservationDate;

    @NotNull
    private LocalTime reservationTime;

    @NotNull
    @Min(1)
    private Integer guestCount;

    @Enumerated(EnumType.STRING)
    private ReservationStatusEnum status = ReservationStatusEnum.PENDING;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "table_id", referencedColumnName = "id")
    private TableEntity table;

    @ManyToMany
    @JoinTable(
            name = "reservation_tables",
            joinColumns = @JoinColumn(name = "reservation_id"),
            inverseJoinColumns = @JoinColumn(name = "table_id")
    )
    private Set<TableEntity> tables = new LinkedHashSet<>();

    @NotNull
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private UserEntity user;


    public TableReservation() {
    }

    public LocalDate getReservationDate() {
        return reservationDate;
    }

    public TableReservation setReservationDate(LocalDate reservationDate) {
        this.reservationDate = reservationDate;
        return this;
    }

    public LocalTime getReservationTime() {
        return reservationTime;
    }

    public TableReservation setReservationTime(LocalTime reservationTime) {
        this.reservationTime = reservationTime;
        return this;
    }

    public Integer getGuestCount() {
        return guestCount;
    }

    public TableReservation setGuestCount(Integer guestCount) {
        this.guestCount = guestCount;
        return this;
    }

    public ReservationStatusEnum getStatus() {
        return status;
    }

    public TableReservation setStatus(ReservationStatusEnum status) {
        this.status = status;
        return this;
    }

    public TableEntity getTable() {
        return table;
    }

    public TableReservation setTable(TableEntity table) {
        this.table = table;
        return this;
    }

    public Set<TableEntity> getTables() {
        return tables;
    }

    public TableReservation setTables(Set<TableEntity> tables) {
        this.tables = tables;
        return this;
    }

    public UserEntity getUser() {
        return user;
    }

    public TableReservation setUser(UserEntity user) {
        this.user = user;
        return this;
    }
}
