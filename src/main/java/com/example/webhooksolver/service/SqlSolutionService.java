package com.example.webhooksolver.service;

import com.example.webhooksolver.config.SolverProperties;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Service;

@Service
public class SqlSolutionService {

    private final SolverProperties solverProperties;
    private final AtomicReference<String> lastSolvedQuery = new AtomicReference<>();

    public SqlSolutionService(SolverProperties solverProperties) {
        this.solverProperties = solverProperties;
    }

    public String solveAndStore() {
        String finalQuery = solverProperties.getFinalQuery();

        if (finalQuery == null || finalQuery.isBlank()) {
            throw new IllegalStateException("Final SQL query is not configured.");
        }

        lastSolvedQuery.set(finalQuery);
        return finalQuery;
    }

    public String getLastSolvedQuery() {
        return lastSolvedQuery.get();
    }
}
