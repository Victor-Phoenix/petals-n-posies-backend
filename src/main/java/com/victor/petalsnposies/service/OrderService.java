
package com.victor.petalsnposies.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import com.stripe.param.checkout.SessionCreateParams.BillingAddressCollection;
import com.stripe.param.checkout.SessionCreateParams.ShippingAddressCollection.AllowedCountry;
import com.victor.petalsnposies.dto.OrderItemRequestDTO;
import com.victor.petalsnposies.dto.OrderRequestDTO;
import com.victor.petalsnposies.model.Flower;
import com.victor.petalsnposies.model.Order;
import com.victor.petalsnposies.model.OrderItem;
import com.victor.petalsnposies.model.OrderStatus;
import com.victor.petalsnposies.model.Variant;
import com.victor.petalsnposies.repository.FlowerRepository;
import com.victor.petalsnposies.repository.OrderRepository;
@Service

public class OrderService {
	@Value("${app.frontend.url}")
	private String frontendUrl;
	
	private final OrderRepository orderRepository;
	private final FlowerRepository flowerRepository;
	public OrderService(OrderRepository orderRepository, FlowerRepository flowerRepository) {
		this.orderRepository = orderRepository;
		this.flowerRepository = flowerRepository;
	}	

	
	private String createStripeCheckoutSession(Order order) {
		try {
			SessionCreateParams.Builder builder = SessionCreateParams.builder()
					.setMode(SessionCreateParams.Mode.PAYMENT)
					.setSuccessUrl(frontendUrl+ "/success?session_id={CHECKOUT_SESSION_ID}")
					.setCancelUrl(frontendUrl+"/cancel")
					.setBillingAddressCollection(BillingAddressCollection.REQUIRED)
					.setShippingAddressCollection(SessionCreateParams.ShippingAddressCollection.builder().addAllowedCountry(AllowedCountry.US).build());
			builder.setAutomaticTax(SessionCreateParams.AutomaticTax.builder().setEnabled(true).build());
			builder.setPhoneNumberCollection(SessionCreateParams.PhoneNumberCollection.builder().setEnabled(true).build());



			for (OrderItem item : order.getOrderItems()) {
				builder.addLineItem(
						SessionCreateParams.LineItem.builder()
						.setQuantity(item.getQuantity().longValue())
						.setPriceData(
								SessionCreateParams.LineItem.PriceData.builder()
								.setCurrency("usd")
								.setUnitAmount(item.getUnitPrice().multiply(BigDecimal.valueOf(100)).longValue())
								.setProductData(
										SessionCreateParams.LineItem.PriceData.ProductData.builder()
										.setName(item.getFlowerName() + " - " + item.getVariantType())
										.build()
										)
								.build()
								)
						.build()
						);
			}
			Session session = Session.create(builder.build());
			order.setStripeSessionId(session.getId());

			orderRepository.save(order);

			return session.getUrl();

		}catch(Exception e) {
			throw new RuntimeException("Stripe session creation failed");
		}
	}

	public Order updateOrderStatus(Long id, String rawStatus) {
	    Order order = orderRepository.findById(id)
	            .orElseThrow(() -> new IllegalArgumentException("Order not found: " + id));

	    if (rawStatus == null || rawStatus.isBlank()) {
	        throw new IllegalArgumentException("Status is required");
	    }

	    OrderStatus targetStatus;
	    try {
	        targetStatus = OrderStatus.valueOf(rawStatus.trim().toUpperCase());
	    } catch (IllegalArgumentException ex) {
	        throw new IllegalArgumentException("Invalid order status: " + rawStatus);
	    }

	    OrderStatus currentStatus = order.getOrderStatus();
	    if (currentStatus == null) {
	        if (targetStatus != OrderStatus.PENDING) {
	            throw new IllegalStateException("New order must start in PENDING status");
	        }
	    } else if (!isValidTransition(currentStatus, targetStatus)) {
	        throw new IllegalStateException(
	                "Invalid status transition from " + currentStatus + " to " + targetStatus
	        );
	    }

	    order.setOrderStatus(targetStatus);
	    return orderRepository.save(order);
	}

	private boolean isValidTransition(OrderStatus current, OrderStatus target) {
	    if (current == target) {
	        return true;
	    }
	    return switch (current) {
	        case PENDING -> target == OrderStatus.OUT_FOR_DELIVERY;
	        case OUT_FOR_DELIVERY -> target == OrderStatus.DELIVERED;
	        case DELIVERED -> false;
	    };
	}
	//Method used in Cart in frontend to create shippingOrder in Stripe checkout
	public Order createOrder(OrderRequestDTO dto) {
		if(dto == null) {
			throw new NullPointerException();
		}
		Order order = new Order();
		List<OrderItem> items = new ArrayList<>();

		BigDecimal total = BigDecimal.ZERO;

		for(OrderItemRequestDTO item: dto.getItems()) {

			Flower flower = flowerRepository.findById(item.getFlowerId()).orElseThrow();
			Variant variant = flower.findVariant(item.getVariantType());
			if(variant == null) {
				throw new IllegalArgumentException();
			}

			BigDecimal unitPrice =  variant.getPrice();
			BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.getQuantity())) ;

			OrderItem orderItem = new OrderItem();
			orderItem.setFlowerId(flower.getId());
			orderItem.setFlowerName(flower.getName());
			orderItem.setVariantType(variant.getType());
			orderItem.setUnitPrice(unitPrice);
			orderItem.setQuantity(item.getQuantity());
			orderItem.setLineTotal(lineTotal);
			orderItem.setOrder(order);


			items.add(orderItem);
			total = total.add(lineTotal);
			
		}

		order.setOrderItems(items);
		order.setTotalPrice(total);
		// Customer name is saved in cart
		//		    order.setCustomerName(dto.getCustomerName());

		if(dto.getDeliveryDate() != null ){
			order.setDeliveryDate(dto.getDeliveryDate());
		}
		order.setPaymentStatus("PENDING");
		return orderRepository.save(order);
	}

	public String initiatePayment(Long orderId) {
		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new RuntimeException("Order not found"));
		if ("PAID".equals(order.getPaymentStatus())) {
			throw new RuntimeException("Order already paid");
		}

		return createStripeCheckoutSession(order);
	}


	

	public List<Order> getAllOrders() {
		List<Order> result = orderRepository.findAll().stream().filter(element -> element.getPaymentStatus().equals("PAID")).toList() ;
	
		return result ;
	}

	public Order getOrder(Long id) {
		return orderRepository.findById(id).orElse(null);
	}

	public Order getOrderBySessionId(String stripeSessionId) {

		Order res = orderRepository.findByStripeSessionId(stripeSessionId).orElseThrow(()-> new RuntimeException("Could not find resource"));    

		return res;
	}
	public Order save(Order order) {
		return orderRepository.save(order);
	}
}
