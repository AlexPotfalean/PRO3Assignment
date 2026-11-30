package dk.via.pro3.messaging;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "outbox_messages")
public class OutboxMessage {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "routing_key", nullable = false)
  private String routingKey;

  @Column(nullable = false, length = 4000)
  private String payload;

  @Column(nullable = false)
  private boolean sent;

  @Column(name = "created_at", nullable = false)
  private Instant createdAt = Instant.now();

  protected OutboxMessage() {
  }

  public OutboxMessage(String routingKey, String payload) {
    this.routingKey = routingKey;
    this.payload = payload;
  }

  public Long getId() { return id; }
  public String getRoutingKey() { return routingKey; }
  public String getPayload() { return payload; }
  public boolean isSent() { return sent; }
  public Instant getCreatedAt() { return createdAt; }
  public void markSent() { this.sent = true; }
}