package com.wallet.transaction.dto;

import java.util.List;

public record TransactionHistoryResponse(
        List<TransactionHistoryItem> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean last
) {}