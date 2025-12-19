package com.example.mongodbjpa.controller;

import com.example.mongodbjpa.service.QueryAnalyzerService;
import lombok.RequiredArgsConstructor;
import org.bson.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller to analyze MongoDB queries and detect COLLSCAN (Full Table Scans)
 */
@RestController
@RequestMapping("/api/analyze")
@RequiredArgsConstructor
public class QueryAnalyzerController {

    private final QueryAnalyzerService queryAnalyzerService;

    /**
     * ========================================
     * EXPLAIN a specific query
     * ========================================
     * POST /api/analyze/explain
     * 
     * Request Body:
     * {
     *   "collection": "users",
     *   "query": { "email": "test@example.com" }
     * }
     * 
     * Response includes:
     * - winningPlan.stage: COLLSCAN or IXSCAN
     * - totalDocsExamined: Documents scanned
     * - nReturned: Documents returned
     */
    @PostMapping("/explain")
    public ResponseEntity<Document> explainQuery(@RequestBody Map<String, Object> request) {
        String collection = (String) request.get("collection");
        @SuppressWarnings("unchecked")
        Map<String, Object> queryMap = (Map<String, Object>) request.get("query");
        Document query = new Document(queryMap);
        
        Document result = queryAnalyzerService.explainQuery(collection, query);
        return ResponseEntity.ok(result);
    }

    /**
     * ========================================
     * Check if query uses an index
     * ========================================
     * POST /api/analyze/uses-index
     * 
     * Returns: { "usesIndex": true/false, "scanType": "IXSCAN/COLLSCAN" }
     */
    @PostMapping("/uses-index")
    public ResponseEntity<Document> checkIndexUsage(@RequestBody Map<String, Object> request) {
        String collection = (String) request.get("collection");
        @SuppressWarnings("unchecked")
        Map<String, Object> queryMap = (Map<String, Object>) request.get("query");
        Document query = new Document(queryMap);
        
        boolean usesIndex = queryAnalyzerService.isQueryUsingIndex(collection, query);
        
        Document response = new Document();
        response.put("usesIndex", usesIndex);
        response.put("scanType", usesIndex ? "IXSCAN (Index Scan)" : "COLLSCAN (Full Table Scan)");
        response.put("recommendation", usesIndex ? 
                "Query is efficient ✅" : 
                "Consider adding an index on queried fields ⚠️");
        
        return ResponseEntity.ok(response);
    }

    /**
     * ========================================
     * Get all indexes for a collection
     * ========================================
     * GET /api/analyze/indexes/{collection}
     */
    @GetMapping("/indexes/{collection}")
    public ResponseEntity<Document> getIndexes(@PathVariable String collection) {
        Document indexes = queryAnalyzerService.getCollectionIndexes(collection);
        return ResponseEntity.ok(indexes);
    }

    /**
     * ========================================
     * Analyze all common queries
     * ========================================
     * GET /api/analyze/report
     * 
     * Tests common queries and reports which use indexes vs COLLSCAN
     */
    @GetMapping("/report")
    public ResponseEntity<Document> analyzeAllQueries() {
        Document report = queryAnalyzerService.analyzeCommonQueries();
        return ResponseEntity.ok(report);
    }

    /**
     * ========================================
     * Create recommended indexes
     * ========================================
     * POST /api/analyze/create-indexes
     * 
     * Creates indexes on commonly queried fields
     */
    @PostMapping("/create-indexes")
    public ResponseEntity<Document> createIndexes() {
        queryAnalyzerService.createRecommendedIndexes();
        
        Document response = new Document();
        response.put("status", "success");
        response.put("message", "Recommended indexes created");
        response.put("indexesCreated", new String[]{
                "users.first_name",
                "users.address.city",
                "users.age",
                "products.category",
                "products.tags",
                "products.price",
                "products.category + products.active (compound)"
        });
        
        return ResponseEntity.ok(response);
    }
}

