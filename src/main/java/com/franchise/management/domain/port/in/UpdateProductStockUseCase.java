package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.Product;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface UpdateProductStockUseCase {

	Mono<Product> updateStock(UUID productId, int stock);
}
