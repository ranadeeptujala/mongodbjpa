package com.example.mongodbjpa.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

/**
 * Service to analyze MongoDB queries and detect full table scans (COLLSCAN)
 * 
 * Query Types:
 * - COLLSCAN: Full Collection Scan (BAD - scans every document)
 * - IXSCAN: Index Scan (GOOD - uses index)
 * - FETCH: Retrieves documents after index lookup
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class QueryAnalyzerService {

    private final MongoTemplate mongoTemplate;

    /**
     * ========================================
     * EXPLAIN a query to check execution plan
     * ========================================
     * 
     * Returns the query execution plan including:
     * - winningPlan.stage: COLLSCAN (bad) or IXSCAN (good)
     * - docsExamined: Number of documents scanned
     * - nReturned: Number of documents returned
     * - executionTimeMillis: Query execution time
     */
    public Document explainQuery(String collectionName, Document query) {
        Document explainCommand = new Document();
        explainCommand.put("explain", new Document()
                .append("find", collectionName)
                .append("filter", query));
        explainCommand.put("verbosity", "executionStats");

        Document result = mongoTemplate.getDb().runCommand(explainCommand);
        
        // Log the important parts
        analyzeExplainResult(result, collectionName, query);
        
        return result;
    }

    /**
     * Analyze explain result and log warnings for COLLSCAN
     */
    private void analyzeExplainResult(Document result, String collectionName, Document query) {
        try {
            Document queryPlanner = (Document) result.get("queryPlanner");
            Document winningPlan = (Document) queryPlanner.get("winningPlan");
            String stage = winningPlan.getString("stage");

            Document executionStats = (Document) result.get("executionStats");
            int docsExamined = executionStats.getInteger("totalDocsExamined", 0);
            int docsReturned = executionStats.getInteger("nReturned", 0);
            long executionTime = executionStats.getLong("executionTimeMillis");

            log.info("========== QUERY ANALYSIS ==========");
            log.info("Collection: {}", collectionName);
            log.info("Query: {}", query.toJson());
            log.info("Stage: {}", stage);
            log.info("Documents Examined: {}", docsExamined);
            log.info("Documents Returned: {}", docsReturned);
            log.info("Execution Time: {} ms", executionTime);

            // WARNING for COLLSCAN
            if ("COLLSCAN".equals(stage)) {
                log.warn("⚠️  FULL TABLE SCAN DETECTED! (COLLSCAN)");
                log.warn("⚠️  Consider adding an index on the queried fields");
                log.warn("⚠️  Scanned {} documents to return {} results", docsExamined, docsReturned);
            } else if ("IXSCAN".equals(stage)) {
                log.info("✅ Using INDEX SCAN (IXSCAN) - Efficient query");
                Document inputStage = (Document) winningPlan.get("inputStage");
                if (inputStage != null) {
                    String indexName = inputStage.getString("indexName");
                    log.info("✅ Index used: {}", indexName);
                }
            }

            // Check efficiency ratio
            if (docsReturned > 0 && docsExamined > docsReturned * 10) {
                log.warn("⚠️  LOW EFFICIENCY: Examined {} docs to return {} (ratio: {}:1)",
                        docsExamined, docsReturned, docsExamined / docsReturned);
            }

            log.info("=====================================");

        } catch (Exception e) {
            log.error("Error analyzing explain result: {}", e.getMessage());
        }
    }

    /**
     * ========================================
     * Check if a specific query uses an index
     * ========================================
     */
    public boolean isQueryUsingIndex(String collectionName, Document query) {
        Document result = explainQuery(collectionName, query);
        
        try {
            Document queryPlanner = (Document) result.get("queryPlanner");
            Document winningPlan = (Document) queryPlanner.get("winningPlan");
            String stage = winningPlan.getString("stage");
            
            return !"COLLSCAN".equals(stage);
        } catch (Exception e) {
            log.error("Error checking index usage: {}", e.getMessage());
            return false;
        }
    }

    /**
     * ========================================
     * Get all indexes for a collection
     * ========================================
     */
    public Document getCollectionIndexes(String collectionName) {
        Document result = new Document();
        
        mongoTemplate.getDb().getCollection(collectionName)
                .listIndexes()
                .forEach(index -> {
                    String indexName = index.getString("name");
                    Document key = (Document) index.get("key");
                    result.put(indexName, key);
                    log.info("Index '{}' on fields: {}", indexName, key.toJson());
                });
        
        return result;
    }

    /**
     * ========================================
     * Analyze all queries for COLLSCAN
     * ========================================
     * Returns a report of query patterns
     */
    public Document analyzeCommonQueries() {
        Document report = new Document();

        // Test common user queries
        log.info("\n========== ANALYZING USER QUERIES ==========");
        
        // Query by email (should use index - we have unique index)
        Document emailQuery = new Document("email", "test@example.com");
        boolean emailIndexed = isQueryUsingIndex("users", emailQuery);
        report.put("findByEmail", emailIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        // Query by firstName (no index by default)
        Document firstNameQuery = new Document("first_name", "John");
        boolean firstNameIndexed = isQueryUsingIndex("users", firstNameQuery);
        report.put("findByFirstName", firstNameIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        // Query by age (no index)
        Document ageQuery = new Document("age", new Document("$gt", 25));
        boolean ageIndexed = isQueryUsingIndex("users", ageQuery);
        report.put("findByAgeGreaterThan", ageIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        // Query by city (nested field, no index)
        Document cityQuery = new Document("address.city", "New York");
        boolean cityIndexed = isQueryUsingIndex("users", cityQuery);
        report.put("findByAddressCity", cityIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        log.info("\n========== ANALYZING PRODUCT QUERIES ==========");

        // Query by category (no index)
        Document categoryQuery = new Document("category", "Electronics");
        boolean categoryIndexed = isQueryUsingIndex("products", categoryQuery);
        report.put("findByCategory", categoryIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        // Query by tags (array field)
        Document tagsQuery = new Document("tags", "apple");
        boolean tagsIndexed = isQueryUsingIndex("products", tagsQuery);
        report.put("findByTagsContaining", tagsIndexed ? "INDEXED ✅" : "COLLSCAN ⚠️");

        log.info("\n========== QUERY ANALYSIS REPORT ==========");
        report.forEach((query, status) -> log.info("{}: {}", query, status));

        return report;
    }

    /**
     * ========================================
     * Create recommended indexes
     * ========================================
     */
    public void createRecommendedIndexes() {
        log.info("Creating recommended indexes...");

        // Index on users.first_name
        mongoTemplate.getDb().getCollection("users")
                .createIndex(new Document("first_name", 1));
        log.info("Created index on users.first_name");

        // Index on users.address.city
        mongoTemplate.getDb().getCollection("users")
                .createIndex(new Document("address.city", 1));
        log.info("Created index on users.address.city");

        // Index on users.age
        mongoTemplate.getDb().getCollection("users")
                .createIndex(new Document("age", 1));
        log.info("Created index on users.age");

        // Index on products.category
        mongoTemplate.getDb().getCollection("products")
                .createIndex(new Document("category", 1));
        log.info("Created index on products.category");

        // Index on products.tags (for array queries)
        mongoTemplate.getDb().getCollection("products")
                .createIndex(new Document("tags", 1));
        log.info("Created index on products.tags");

        // Index on products.price (for range queries)
        mongoTemplate.getDb().getCollection("products")
                .createIndex(new Document("price", 1));
        log.info("Created index on products.price");

        // Compound index on products (category + active)
        mongoTemplate.getDb().getCollection("products")
                .createIndex(new Document("category", 1).append("active", 1));
        log.info("Created compound index on products.category + products.active");

        log.info("All recommended indexes created!");
    }
}

