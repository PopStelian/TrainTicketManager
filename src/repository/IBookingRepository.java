package repository;

import model.Booking;

import java.util.List;
import java.util.Optional;

public interface IBookingRepository {
    List<Booking> findAll();

    Optional<Booking> findById(String id);

    List<Booking> findByTrainId(String trainId);

    void save(Booking booking);

    boolean deleteById(String id);

    void deleteByTrainId(String trainId);
}


