package com.gio.secureops.product;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(
    name="app.jobs.low-stock-report.enable",
    havingValue="true",
    matchIfMissing=true
)
public class LowStockReportJob {
    
    private static final Logger log =
        LoggerFactory.getLogger(LowStockReportJob.class);

    private final ProductRepository productRepository;
    private final int lowStockThreshold;

    public LowStockReportJob(
        ProductRepository productRepository,
        @Value("${app.inventory.low-stock-threshold:5}") int lowStockThreshold
    ) {
        this.productRepository = productRepository;
        this.lowStockThreshold = lowStockThreshold;
    }

    @Scheduled(
        initialDelayString = "${app.jobs.low-stock-report.initial-delay-ms:10000}",
        fixedDelayString = "${app.jobs.low-stock-report.fixed-delay-ms:30000}"
    )
    @Transactional(readOnly = true)
    public void logLowStockProducts() {

        List<Product> lowStocks = productRepository
            .findByStockQuantityLessThanEqualOrderByStockQuantityAsc(lowStockThreshold);

        if (lowStocks.isEmpty()) {
            log.info("Low-stock report completed: threshold={}, lowStockCount=0",
                lowStockThreshold
            );
            return;
        }

        log.info("Low-stock report found products: threshold={}, lowStockcount={}",
            lowStockThreshold,
            lowStocks.size()
        );

        for (Product p: lowStocks) {
            log.warn("Low-stock product: productId={}, stockQuantity={}",
                p.getId(),
                p.getStockQuantity()
            );
        }
    }

}
