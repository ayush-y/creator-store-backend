package org.example.creatorstore.services;

import jakarta.transaction.Transactional;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.example.creatorstore.dto.OrderItemRequest;
import org.example.creatorstore.dto.OrderRequest;
import org.example.creatorstore.entities.Order;
import org.example.creatorstore.entities.OrderItem;
import org.example.creatorstore.entities.Product;
import org.example.creatorstore.repositories.OrderRepository;
import org.example.creatorstore.repositories.ProductRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    private final ProductRepository productRepository;

    @Transactional
    public Order createOrder(OrderRequest orderRequest){

        List<OrderItem> orderItems = new ArrayList<>();

        BigDecimal totalPrice = new BigDecimal(0);
        Order order = new Order();

        order.setCustomerName(orderRequest.getCustomerName());
        order.setCustomerEmail(orderRequest.getCustomerEmail());
        order.setStatus("CONFIRMED");

        for(OrderItemRequest itemRequest : orderRequest.getItems()){
            Product product = productRepository.findById(
                    itemRequest .getProductId()
            ).orElseThrow(()-> new RuntimeException(
                    "Product is not found with id "+ itemRequest.getProductId()
            ));

            /*
                Check product stock
             */

            if(product.getStockQuantity() < itemRequest.getQuantity()){
                throw  new RuntimeException("Not enough stock for the item "+ itemRequest);
            }
            /*
            Calculate price
             */
            BigDecimal priceOfItem = product.getPrice()
                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

            totalPrice = totalPrice.add(priceOfItem);

            /*
            update the latest quantity
             */
            product.setStockQuantity(
                    product.getStockQuantity() - itemRequest.getQuantity()
            );
            productRepository.save(product);

            //Using builder pattern to build object

            OrderItem orderItem = OrderItem.builder().
                    order(order)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .priceAtPurchase(product.getPrice())
                    .build();

            orderItems.add(orderItem);
        }
        order.setTotalPrice(totalPrice);
        order.setOrderItems(orderItems);

        return orderRepository.save(order);
    }
}
