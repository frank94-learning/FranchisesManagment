package com.franchise.management.domain.port.in;

import com.franchise.management.domain.model.TopStockProduct;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface GetTopStockProductsUseCase {

	Flux<TopStockProduct> getTopStockProducts(UUID franchiseId);
}
