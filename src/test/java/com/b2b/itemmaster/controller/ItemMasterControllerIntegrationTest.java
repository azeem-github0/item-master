package com.b2b.itemmaster.controller;

import com.b2b.itemmaster.entity.GstMaster;
import com.b2b.itemmaster.entity.ItemMaster;
import com.b2b.itemmaster.entity.UnitMaster;
import com.b2b.itemmaster.repository.GstMasterRepository;
import com.b2b.itemmaster.repository.ItemMasterRepository;
import com.b2b.itemmaster.repository.UnitMasterRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ItemMasterControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ItemMasterRepository itemMasterRepository;

    @Autowired
    private UnitMasterRepository unitMasterRepository;

    @Autowired
    private GstMasterRepository gstMasterRepository;

    private UnitMaster unitNos;
    private GstMaster gst18;
    private ItemMaster sampleItem;

    @BeforeEach
    void setUp() {
        itemMasterRepository.deleteAllInBatch();
        gstMasterRepository.deleteAllInBatch();
        unitMasterRepository.deleteAllInBatch();

        unitNos = unitMasterRepository.save(UnitMaster.builder().unitName("Nos").build());
        gst18 = gstMasterRepository.save(GstMaster.builder().hsnCode("8471").gstRate(BigDecimal.valueOf(18.00)).build());

        sampleItem = itemMasterRepository.save(ItemMaster.builder()
                .itemCode("ITM001")
                .itemName("Dell Laptop")
                .description("Core i5 Laptop")
                .unit(unitNos)
                .hsnCode("8471")
                .gstRate(BigDecimal.valueOf(18.00))
                .purchasePrice(BigDecimal.valueOf(35000.00))
                .sellingPrice(BigDecimal.valueOf(42000.00))
                .stockQty(50)
                .status("ACTIVE")
                .build());
    }

    @Test
    void createItem_Success() throws Exception {
        String requestBody = """
                {
                  "itemCode": "ITM002",
                  "itemName": "Lenovo ThinkPad",
                  "description": "Core i7 Laptop",
                  "unitId": %d,
                  "hsnCode": "8471",
                  "purchasePrice": 45000.00,
                  "sellingPrice": 52000.00,
                  "stockQty": 20,
                  "status": "ACTIVE"
                }
                """.formatted(unitNos.getUnitId());

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemCode", is("ITM002")))
                .andExpect(jsonPath("$.gstRate", is(18.00)))
                .andExpect(jsonPath("$.unit.unitName", is("Nos")));
    }

    @Test
    void createItem_ValidationError_SellingLessThanPurchase() throws Exception {
        String requestBody = """
                {
                  "itemCode": "ITM002",
                  "itemName": "Lenovo ThinkPad",
                  "description": "Core i7 Laptop",
                  "unitId": %d,
                  "hsnCode": "8471",
                  "purchasePrice": 45000.00,
                  "sellingPrice": 40000.00,
                  "stockQty": 20,
                  "status": "ACTIVE"
                }
                """.formatted(unitNos.getUnitId());

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Bad Request")))
                .andExpect(jsonPath("$.message", containsString("Selling Price")));
    }

    @Test
    void getAllItems_Success() throws Exception {
        mockMvc.perform(get("/api/items?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].itemCode", is("ITM001")));
    }

    @Test
    void searchItems_Success() throws Exception {
        mockMvc.perform(get("/api/items/search?keyword=laptop"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].itemName", is("Dell Laptop")));

        mockMvc.perform(get("/api/items/search?keyword=keyboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void filterByGst_Success() throws Exception {
        mockMvc.perform(get("/api/items/gst/18.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].itemCode", is("ITM001")));

        mockMvc.perform(get("/api/items/gst/5.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(0)));
    }

    @Test
    void deleteItem_Success() throws Exception {
        mockMvc.perform(delete("/api/items/" + sampleItem.getItemId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/items/" + sampleItem.getItemId()))
                .andExpect(status().isNotFound());
    }
}
