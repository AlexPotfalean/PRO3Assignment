package dk.via.pro3.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@EnableScheduling
public class MessagingConfig {

  @Bean
  TopicExchange eventsExchange() {
    return new TopicExchange(Messaging.EXCHANGE, true, false);
  }

  /** Records are sent and received as JSON. */
  @Bean
  MessageConverter jsonMessageConverter() {
    return new JacksonJsonMessageConverter();
  }

  private static Binding bind(String queue, String routingKey) {
    return new Binding(queue, Binding.DestinationType.QUEUE, Messaging.EXCHANGE, routingKey, null);
  }

  // Station 2 subscribes to arriving animals
  @Bean @Profile("station2") Queue station2Animals() { return new Queue("station2.animals", true); }
  @Bean @Profile("station2") Binding station2AnimalsBinding() { return bind("station2.animals", Messaging.ANIMAL_REGISTERED); }

  // Station 3 subscribes to registered parts
  @Bean @Profile("station3") Queue station3Parts() { return new Queue("station3.parts", true); }
  @Bean @Profile("station3") Binding station3PartsBinding() { return bind("station3.parts", Messaging.PART_REGISTERED); }

  // Recall subscribes to parts and products
  @Bean @Profile("recall") Queue recallParts() { return new Queue("recall.parts", true); }
  @Bean @Profile("recall") Binding recallPartsBinding() { return bind("recall.parts", Messaging.PART_REGISTERED); }
  @Bean @Profile("recall") Queue recallProducts() { return new Queue("recall.products", true); }
  @Bean @Profile("recall") Binding recallProductsBinding() { return bind("recall.products", Messaging.PRODUCT_CREATED); }
}