package com.webtruyen.bespring.dto.buyhistories;

import lombok.Data;

import java.util.List;

@Data
public class UpdateBuyHistoryRequest {
    private String note;
    private String chapter;
    private List<String> user;
}
