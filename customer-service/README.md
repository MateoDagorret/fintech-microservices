# customer-service

Gestiona clientes y expone `GET /customers/{id}/products`, que consulta `product-service` a través de `ProductClient` (Feign) y el descubrimiento de Eureka.

Nombre de servicio Eureka: `customer-service`. Puerto (configurado remotamente): `8081`.
