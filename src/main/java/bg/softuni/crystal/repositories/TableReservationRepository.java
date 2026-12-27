package bg.softuni.crystal.repositories;

import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.domain.entities.TableReservation;
import bg.softuni.crystal.domain.entities.UserEntity;
import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;


public interface TableReservationRepository extends JpaRepository<TableReservation, Long> {
    List<TableReservation> findByReservationDate(LocalDate reservationDate);

    List<TableReservation> findByTable(TableEntity table);

    List<TableReservation> findByUser(UserEntity user);

    boolean existsByTableAndReservationDateAndStatusNot(
            TableEntity table,
            LocalDate reservationDate,
            ReservationStatusEnum status
    );

    List<TableReservation> findByReservationDateAndStatusNot(
            LocalDate reservationDate,
            ReservationStatusEnum status
    );
}
