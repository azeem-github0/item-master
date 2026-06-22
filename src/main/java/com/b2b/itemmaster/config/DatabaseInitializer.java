package com.b2b.itemmaster.config;

import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    private final UnitMasterRepository unitMasterRepository;
    private final GstMasterRepository gstMasterRepository;
    private final ItemMasterRepository itemMasterRepository;

    @Override
    public void run(String... args) {
        log.info("Checking database state for seeding...");
        
        // 1. Seed Unit Master
        if (unitMasterRepository.count() == 0) {
            log.info("Seeding Unit Master data...");
            List<UnitMaster> units = Arrays.asList(
                    UnitMaster.builder().unitName("Nos").build(),
                    UnitMaster.builder().unitName("Kg").build(),
                    UnitMaster.builder().unitName("Gram").build(),
                    UnitMaster.builder().unitName("Litre").build(),
                    UnitMaster.builder().unitName("Meter").build(),
                    UnitMaster.builder().unitName("Box").build(),
                    UnitMaster.builder().unitName("Packet").build()
            );
            unitMasterRepository.saveAll(units);
        }

        // 2. Seed GST Master
        if (gstMasterRepository.count() == 0) {
            log.info("Seeding GST Master data...");
            List<GstMaster> gstRates = Arrays.asList(
                    GstMaster.builder().hsnCode("1001").gstRate(BigDecimal.valueOf(0.00)).build(),
                    GstMaster.builder().hsnCode("2106").gstRate(BigDecimal.valueOf(5.00)).build(),
                    GstMaster.builder().hsnCode("3304").gstRate(BigDecimal.valueOf(18.00)).build(),
                    GstMaster.builder().hsnCode("8471").gstRate(BigDecimal.valueOf(18.00)).build()
            );
            gstMasterRepository.saveAll(gstRates);
        }

        // 3. Seed Item Master
        if (itemMasterRepository.count() == 0) {
            log.info("Seeding Item Master data...");
            UnitMaster unitNos = unitMasterRepository.findByUnitNameIgnoreCase("Nos")
                    .orElse(null);
            UnitMaster unitPacket = unitMasterRepository.findByUnitNameIgnoreCase("Packet")
                    .orElse(null);
            UnitMaster unitGram = unitMasterRepository.findByUnitNameIgnoreCase("Gram")
                    .orElse(null);

            if (unitNos != null) {
                itemMasterRepository.save(ItemMaster.builder()
                        .itemCode("ITM001")
                        .itemName("Dell Laptop")
                        .description("Core i5 Laptop, 16GB RAM, 512GB SSD")
                        .unit(unitNos)
                        .hsnCode("8471")
                        .gstRate(BigDecimal.valueOf(18.00))
                        .purchasePrice(BigDecimal.valueOf(35000.00))
                        .sellingPrice(BigDecimal.valueOf(42000.00))
                        .stockQty(50)
                        .status("ACTIVE")
                        .build());
            }

            if (unitPacket != null) {
                itemMasterRepository.save(ItemMaster.builder()
                        .itemCode("ITM002")
                        .itemName("Basmati Rice 1kg")
                        .description("Premium Basmati Rice packet")
                        .unit(unitPacket)
                        .hsnCode("1001")
                        .gstRate(BigDecimal.valueOf(0.00))
                        .purchasePrice(BigDecimal.valueOf(90.00))
                        .sellingPrice(BigDecimal.valueOf(110.00))
                        .stockQty(200)
                        .status("ACTIVE")
                        .build());
            }

            if (unitGram != null) {
                itemMasterRepository.save(ItemMaster.builder()
                        .itemCode("ITM003")
                        .itemName("Face Cream")
                        .description("Moisturizing Face Cream 50g")
                        .unit(unitGram)
                        .hsnCode("3304")
                        .gstRate(BigDecimal.valueOf(18.00))
                        .purchasePrice(BigDecimal.valueOf(250.00))
                        .sellingPrice(BigDecimal.valueOf(320.00))
                        .stockQty(100)
                        .status("ACTIVE")
                        .build());
            }
        }
        
        log.info("Database initialization completed successfully.");
    }
}
