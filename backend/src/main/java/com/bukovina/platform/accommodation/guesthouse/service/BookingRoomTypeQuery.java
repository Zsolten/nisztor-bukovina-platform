package com.bukovina.platform.accommodation.guesthouse.service;

import java.util.Optional;
import java.util.UUID;

public interface BookingRoomTypeQuery {

  Optional<BookableRoomType> findById(UUID roomTypeId);
}
