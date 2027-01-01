package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.domain.entities.TableReservation;
import bg.softuni.crystal.domain.entities.UserEntity;
import bg.softuni.crystal.domain.enums.ReservationCreationResultEnum;
import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import bg.softuni.crystal.repositories.TableRepository;
import bg.softuni.crystal.repositories.TableReservationRepository;
import bg.softuni.crystal.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final TableReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;
    private static final LocalTime FIRST_RESERVATION_TIME = LocalTime.of(9,0);
    private static final LocalTime LAST_RESERVATION_TIME = LocalTime.of(21, 30);

    public ReservationServiceImpl(
            TableReservationRepository reservationRepository,
            TableRepository tableRepository,
            UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.tableRepository = tableRepository;
        this.userRepository = userRepository;

    }

    @Override
    @Transactional
    public ReservationCreationResultEnum createReservation(ReservationCreateDto reservationData, String userEmail) {

        TableEntity table = tableRepository.findById(reservationData.getTableId())
                .orElse(null);

        if (!isValidReservationTime(reservationData.getReservationTime())) {
            return ReservationCreationResultEnum.INVALID_TIME;
        }

        if (table == null) {
            return ReservationCreationResultEnum.TABLE_NOT_FOUND;
        }

        UserEntity user = userRepository.findByEmail(userEmail)
                .orElse(null);

        if (user == null) {
            return ReservationCreationResultEnum.USER_NOT_FOUND;
        }

        if (table.getCapacity() < reservationData.getGuestCount()) {
            return ReservationCreationResultEnum.CAPACITY_EXCEEDED;
        }

        boolean tableIsReserved =
                reservationRepository.existsByTableAndReservationDateAndStatusNot(
                        table,
                        reservationData.getReservationDate(),
                        ReservationStatusEnum.CANCELLED
                );

        if (tableIsReserved) {
            return ReservationCreationResultEnum.TABLE_ALREADY_RESERVED;
        }

        TableReservation reservation = new TableReservation()
                .setReservationDate(reservationData.getReservationDate())
                .setReservationTime(reservationData.getReservationTime())
                .setGuestCount(reservationData.getGuestCount())
                .setTables(Set.of(table))
                .setUser(user);

        reservationRepository.save(reservation);
        return ReservationCreationResultEnum.CREATED;

    }

    @Override
    public List<TableReservation> findReservationsByUserEmail(String userEmail) {
        UserEntity user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found: " + userEmail));

        return reservationRepository.findByUser(user);
    }

    @Override
    public List<TableReservation> findAllReservations() {
        return reservationRepository.findAll();
    }
    @Override
    @Transactional
    public List<TableEntity> findAvailableTablesForDate(LocalDate date, Integer guestCount) {
        Set<Long> reservedTablesIds =
                reservationRepository.findByReservationDateAndStatusNot(
                                date,
                                ReservationStatusEnum.CANCELLED
                        )
                        .stream()
                        .flatMap(reservation -> {
                            if (reservation.getTables().isEmpty()) {
                                return java.util.stream.Stream.of(reservation.getTable());
                            }

                            return reservation.getTables().stream();
                        })
                        .map(TableEntity::getId)
                        .collect(Collectors.toSet());

        return tableRepository.findAll()
                .stream()
                .filter(table -> !reservedTablesIds.contains(table.getId()))
                .filter(table -> guestCount == null || table.getCapacity() >= guestCount)
                .toList();
    }

    @Override
    @Transactional
    public boolean updateReservationStatus(Long reservationId, ReservationStatusEnum newStatus) {
        TableReservation reservation = reservationRepository.findById(reservationId).orElse(null);

        if (reservation == null || newStatus == null) {
            return false;
        }
        if (reservation.getStatus() == ReservationStatusEnum.CANCELLED && newStatus != ReservationStatusEnum.CANCELLED) {
            return false;
        }

        reservation.setStatus(newStatus);
        return true;

    }

    @Override
    @Transactional
    public boolean cancelReservationByUser(Long reservationId, String userEmail) {
        TableReservation reservation = reservationRepository.findById(reservationId)
                .orElse(null);

        if (reservation == null
                || !reservation.getUser().getEmail().equalsIgnoreCase(userEmail)
                || !LocalDateTime.of(
                reservation.getReservationDate(),
                reservation.getReservationTime()
        ).isAfter(LocalDateTime.now())
                || reservation.getStatus() == ReservationStatusEnum.CANCELLED) {
            return false;
        }

        reservation.setStatus(ReservationStatusEnum.CANCELLED);
        return true;
    }

    private boolean isValidReservationTime(LocalTime time) {
        return time != null
                && !time.isBefore(FIRST_RESERVATION_TIME)
                && !time.isAfter(LAST_RESERVATION_TIME)
                && time.getSecond() == 0
                && time.getNano() == 0;
    }
}
