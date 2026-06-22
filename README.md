# B2B eCommerce Item Master Module

A Spring Boot-based backend module for a B2B eCommerce application where users can manage products (Item Master), Units of Measurement (Unit UOM Master), HSN Codes, and GST rates (GST Master).

This module contains complete CRUD operations, complex business rule validation, pagination, keyword searching, filtering by GST rates, global error handling with structured JSON responses, and a bulk Excel importer using Apache POI.

---

## Technology Stack

- **Backend Framework**: Java 17+ (tested on Java 21) & Spring Boot 3.2.5
- **Database**: MySQL Database (production/runtime), H2 In-Memory Database (unit & integration testing)
- **ORM**: Spring Data JPA with Hibernate
- **Excel Processing**: Apache POI 5.2.5
- **API Documentation**: SpringDoc OpenAPI 2.5.0 (Swagger UI)
- **Dependency Management**: Maven

---

## Project Structure

- `src/main/java`:
  - `com.b2b.itemmaster.entity`: Database entity definitions (`ItemMaster`, `UnitMaster`, `GstMaster`).
  - `com.b2b.itemmaster.repository`: JPA repositories with custom finder and validation queries.
  - `com.b2b.itemmaster.dto`: Data Transfer Objects (DTOs) for API payloads and validation constraints.
  - `com.b2b.itemmaster.service`: Core business logic, unit rules validation, and Excel parsing.
  - `com.b2b.itemmaster.controller`: REST Controllers exposing public endpoints.
  - `com.b2b.itemmaster.exception`: Global exception handler and custom exceptions.
- `src/main/resources`:
  - `application.properties`: Standard properties for server, database connections, and file upload limits.
- `src/test/java` & `src/test/resources`:
  - JUnit 5 / Mockito unit tests and MockMvc integration tests using H2.
- `schema.sql`: MySQL Database schema DDL creation and initial seed data.
- `Item_Master_API_Postman_Collection.json`: Fully configured Postman collection.

---

## Getting Started

### Prerequisites
1. **Java SDK 17+**: Ensure Java 17+ is installed.
2. **Maven**: Ensure Apache Maven is installed (or use the portable setup provided in `C:\Users\user\.gemini\antigravity\scratch\apache-maven-3.9.6`).
3. **MySQL**: A running MySQL database instance.

### Database Setup
1. Open your MySQL client and execute the DDL script found in [schema.sql](file:///C:/Users/user/.gemini/antigravity/scratch/item-master/schema.sql) to create the `item_master_db` database, tables, and seed initial records.
2. Update the credentials in [application.properties](file:///C:/Users/user/.gemini/antigravity/scratch/item-master/src/main/resources/application.properties) if your MySQL server uses a different username, password, or port:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/item_master_db?useSSL=false&serverTimezone=UTC
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

### Compile, Run Tests, and Start the App
Run these commands in PowerShell from the project root directory `C:\Users\user\.gemini\antigravity\scratch\item-master`:

1. **Set Java and Maven Environment Variables** (if not already on your system PATH):
   ```powershell
   $env:JAVA_HOME="C:\Users\user\.vscode\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64"
   $env:M2_HOME="C:\Users\user\.gemini\antigravity\scratch\apache-maven-3.9.6"
   $env:PATH="$env:M2_HOME\bin;$env:JAVA_HOME\bin;$env:PATH"
   ```

2. **Run Tests**:
   ```bash
   mvn clean test
   ```

3. **Start the Spring Boot Application**:
   ```bash
   mvn spring-boot:run
   ```

The server will start on port `8080`.

---

## API Documentation

Once the application is running, you can access the interactive Swagger UI documentation at:
👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

### 1. Unit Master UOM APIs (`/api/units`)
- **POST `/api/units`**: Create a new Unit.
  - *Request Body*: `{"unitName": "Nos"}`
- **GET `/api/units`**: List all Units.
- **GET `/api/units/{id}`**: Get a Unit by ID.
- **PUT `/api/units/{id}`**: Update Unit name by ID.
  - *Request Body*: `{"unitName": "KiloGram"}`
- **DELETE `/api/units/{id}`**: Delete a Unit by ID (blocked if associated with any items).

### 2. GST Master APIs (`/api/gst`)
- **POST `/api/gst`**: Add HSN Code and GST %.
  - *Request Body*: `{"hsnCode": "8471", "gstRate": 18.00}`
- **GET `/api/gst`**: List all GST records. Or search using query: `/api/gst?hsnCode=8471`.
- **GET `/api/gst/{id}`**: Get a GST record by ID.
- **GET `/api/gst/hsn/{hsnCode}`**: Search GST rate details by HSN Code.
- **PUT `/api/gst/{id}`**: Update GST percentage by ID.
  - *Request Body*: `{"hsnCode": "8471", "gstRate": 12.00}`
- **DELETE `/api/gst/{id}`**: Delete a GST record by ID (blocked if associated with any items).

### 3. Item Master APIs (`/api/items`)
- **POST `/api/items`**: Create a new product.
  - *Request Body*:
    ```json
    {
      "itemCode": "ITM001",
      "itemName": "Dell Laptop",
      "description": "Core i5 Laptop, 16GB RAM",
      "unitId": 1,
      "hsnCode": "8471",
      "purchasePrice": 35000.00,
      "sellingPrice": 42000.00,
      "stockQty": 50,
      "status": "ACTIVE"
    }
    ```
  - *Response*: Returns the created item and auto-fetched `gstRate` (e.g. `18.00`).
- **GET `/api/items?page=0&size=20`**: List all items with pagination metadata.
- **GET `/api/items/{id}`**: Retrieve product details by ID.
- **PUT `/api/items/{id}`**: Update an existing product.
- **DELETE `/api/items/{id}`**: Delete a product by ID.
- **GET `/api/items/search?keyword=laptop&page=0&size=20`**: Search products by keyword (scans code, name, and description).
- **GET `/api/items/gst/18?page=0&size=20`**: Filter products matching a specific GST rate percentage.

---

## Excel Import (Bonus Task)

Allows bulk importing of products from an Excel spreadsheet.
- **Endpoint**: `POST /api/items/import`
- **Content-Type**: `multipart/form-data`
- **Parameters**: `file` (the Excel sheet)
- **Columns required in Excel**:
  1. `Item Code` (Unique, not blank)
  2. `Item Name` (Not blank)
  3. `Unit` (UOM Name, must exist in Unit Master, e.g., "Nos" or "Kg")
  4. `HSN Code` (Must exist in GST Master)
  5. `Purchase Price` (Decimal >= 0)
  6. `Selling Price` (Decimal >= Purchase Price)
  7. `Stock Qty` (Integer >= 0)

### Import Result Payload Example
The API processes rows individually, saving valid rows and compiling diagnostic logs for invalid rows:
```json
{
  "totalRows": 2,
  "successCount": 1,
  "failureCount": 1,
  "errors": [
    {
      "rowNumber": 3,
      "errorMessage": "Selling Price (80.00) cannot be less than Purchase Price (100.00) | HSN Code '9999' does not exist in GST Master."
    }
  ]
}
```

---

## Business Validation Rules

This application automatically enforces the following business logic constraints:
1. **Uniqueness**: Product `Item Code` and GST `HSN Code` must be unique.
2. **References**: Added items must reference an existing UOM `Unit ID` and an existing `HSN Code` in GST Master.
3. **Auto-fetching**: The `gstRate` is automatically fetched from the GST Master during creation/update of an item using the provided `hsnCode`.
4. **Price Constraints**: The `Selling Price` must be greater than or equal to the `Purchase Price`.
5. **Status**: Product status must be either `ACTIVE` or `INACTIVE`.
6. **Deletion Constraints**: A UOM or GST record cannot be deleted if there are items currently using them.
