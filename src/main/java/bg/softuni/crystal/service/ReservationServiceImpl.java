package bg.softuni.crystal.service;

import bg.softuni.crystal.domain.dtos.binding.ReservationCreateDto;
import bg.softuni.crystal.domain.entities.TableEntity;
import bg.softuni.crystal.domain.entities.TableReservation;
import bg.softuni.crystal.domain.entities.UserEntity;
import bg.softuni.crystal.domain.enums.ReservationStatusEnum;
import bg.softuni.crystal.repositories.TableRepository;
import bg.softuni.crystal.repositories.TableReservationRepository;
import bg.softuni.crystal.repositories.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationServiceImpl implements ReservationService {

    private final TableReservationRepository reservationRepository;
    private final TableRepository tableRepository;
    private final UserRepository userRepository;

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
    public boolean createReservation(ReservationCreateDto reservationData, String userEmail) {
        TableEntity table = tableRepository.findById(reservationData.getTableId()).orElse(null);

        UserEntity user = userRepository.findByEmail(userEmail).orElse(null);

        if (table == null || user == null) {
            return false;
        }

        if (table.getCapacity() < reservationData.getGuestCount()) {
            return false;
        }

        boolean tableIsReserved = reservationRepository.existsByTableAndReservationDateAndReservationTimeAndStatusNot(
                table,
                reservationData.getReservationDate(),
                reservationData.getReservationTime(),
                ReservationStatusEnum.CANCELLED
        );
        if (tableIsReserved) {
            return false;
        }

        TableReservation reservation = new TableReservation()
                .setReservationDate(reservationData.getReservationDate())
                .setReservationTime(reservationData.getReservationTime())
                .setGuestCount(reservationData.getGuestCount())
                .setTable(table)
                .setUser(user);

        reservationRepository.save(reservation);
        return true;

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
}
