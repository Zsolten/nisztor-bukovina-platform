package com.bukovina.platform.accommodation.guesthouse.service;

import com.bukovina.platform.accommodation.guesthouse.dao.RoomTypeQueryDao;
import org.springframework.stereotype.Service;

@Service
public class RoomTypeQueryService implements BookingRoomTypeQuery {

  private final RoomTypeQueryDao queryDao;

  public RoomTypeQueryService(RoomTypeQueryDao queryDao) {
    this.queryDao = queryDao;
  }

  @Override
  public java.util.Optional<BookableRoomType> findById(java.util.UUID roomTypeId) {
    return queryDao
        .findById(roomTypeId)
        .map(
            row ->
                new BookableRoomType(
                    row.id(),
                    row.guesthouseId(),
                    row.quantity(),
                    row.standardOccupancy(),
                    row.active()));
  }
}
