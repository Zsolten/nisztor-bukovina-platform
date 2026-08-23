package com.bukovina.platform.support.notification.adapter.scheduler;

import com.bukovina.platform.support.notification.dao.NotificationOutboxDao;
import com.bukovina.platform.support.notification.service.NotificationDeliveryService;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "booking.notification", name = "enabled", havingValue = "true")
public class NotificationDeliveryWorker {

  private final NotificationOutboxDao outboxDao;
  private final NotificationDeliveryService deliveryService;

  public NotificationDeliveryWorker(
      NotificationOutboxDao outboxDao, NotificationDeliveryService deliveryService) {
    this.outboxDao = outboxDao;
    this.deliveryService = deliveryService;
  }

  @Scheduled(
      fixedDelayString = "${booking.notification.worker-delay:PT10S}",
      initialDelayString = "${booking.notification.worker-delay:PT10S}")
  public void deliverEligibleNotifications() {
    for (UUID jobId : outboxDao.claimEligible()) {
      deliveryService.deliver(jobId);
    }
  }
}
