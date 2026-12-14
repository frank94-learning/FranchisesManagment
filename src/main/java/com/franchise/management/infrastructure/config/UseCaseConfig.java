package com.franchise.management.infrastructure.config;

import com.franchise.management.application.usecase.AddBranchService;
import com.franchise.management.application.usecase.AddProductService;
import com.franchise.management.application.usecase.CreateFranchiseService;
import com.franchise.management.application.usecase.DeleteProductService;
import com.franchise.management.application.usecase.GetFranchisesService;
import com.franchise.management.application.usecase.GetTopStockProductsService;
import com.franchise.management.application.usecase.UpdateBranchNameService;
import com.franchise.management.application.usecase.UpdateFranchiseNameService;
import com.franchise.management.application.usecase.UpdateProductNameService;
import com.franchise.management.application.usecase.UpdateProductStockService;
import com.franchise.management.domain.port.in.AddBranchUseCase;
import com.franchise.management.domain.port.in.AddProductUseCase;
import com.franchise.management.domain.port.in.CreateFranchiseUseCase;
import com.franchise.management.domain.port.in.DeleteProductUseCase;
import com.franchise.management.domain.port.in.GetFranchisesUseCase;
import com.franchise.management.domain.port.in.GetTopStockProductsUseCase;
import com.franchise.management.domain.port.in.UpdateBranchNameUseCase;
import com.franchise.management.domain.port.in.UpdateFranchiseNameUseCase;
import com.franchise.management.domain.port.in.UpdateProductNameUseCase;
import com.franchise.management.domain.port.in.UpdateProductStockUseCase;
import com.franchise.management.domain.port.out.BranchRepositoryPort;
import com.franchise.management.domain.port.out.FranchiseRepositoryPort;
import com.franchise.management.domain.port.out.ProductRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

	@Bean
	public CreateFranchiseUseCase createFranchiseUseCase(FranchiseRepositoryPort franchiseRepositoryPort) {
		return new CreateFranchiseService(franchiseRepositoryPort);
	}

	@Bean
	public GetFranchisesUseCase getFranchisesUseCase(FranchiseRepositoryPort franchiseRepositoryPort) {
		return new GetFranchisesService(franchiseRepositoryPort);
	}

	@Bean
	public AddBranchUseCase addBranchUseCase(
			FranchiseRepositoryPort franchiseRepositoryPort,
			BranchRepositoryPort branchRepositoryPort
	) {
		return new AddBranchService(franchiseRepositoryPort, branchRepositoryPort);
	}

	@Bean
	public AddProductUseCase addProductUseCase(
			BranchRepositoryPort branchRepositoryPort,
			ProductRepositoryPort productRepositoryPort
	) {
		return new AddProductService(branchRepositoryPort, productRepositoryPort);
	}

	@Bean
	public DeleteProductUseCase deleteProductUseCase(ProductRepositoryPort productRepositoryPort) {
		return new DeleteProductService(productRepositoryPort);
	}

	@Bean
	public UpdateProductStockUseCase updateProductStockUseCase(ProductRepositoryPort productRepositoryPort) {
		return new UpdateProductStockService(productRepositoryPort);
	}

	@Bean
	public GetTopStockProductsUseCase getTopStockProductsUseCase(
			FranchiseRepositoryPort franchiseRepositoryPort,
			ProductRepositoryPort productRepositoryPort
	) {
		return new GetTopStockProductsService(franchiseRepositoryPort, productRepositoryPort);
	}

	@Bean
	public UpdateFranchiseNameUseCase updateFranchiseNameUseCase(FranchiseRepositoryPort franchiseRepository) {
		return new UpdateFranchiseNameService(franchiseRepository);
	}

	@Bean
	public UpdateBranchNameUseCase updateBranchNameUseCase(BranchRepositoryPort branchRepository) {
		return new UpdateBranchNameService(branchRepository);
	}

	@Bean
	public UpdateProductNameUseCase updateProductNameUseCase(ProductRepositoryPort productRepository) {
		return new UpdateProductNameService(productRepository);
	}
}
